package io.github.isaluki.splitty.packcompat.rei;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import io.github.isaluki.splitty.packcompat.PackCompat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.material.Fluid;

/**
 * Turns the stations' recipes into displays. It reads each recipe as JSON, so it needs no classes from the
 * mods that own them.
 */
final class StationRecipes {
	private static final long DROPLETS_PER_MILLIBUCKET = 81;

	private final MinecraftServer server;
	private final DynamicOps<JsonElement> ops;
	/** Fluid id to the bottles, tankards and so on it can be poured into. */
	private final Map<String, EntryIngredient.Builder> poured = new HashMap<>();

	StationRecipes(MinecraftServer server) {
		this.server = server;
		this.ops = server.registryAccess().createSerializationContext(JsonOps.INSTANCE);
	}

	List<StationDisplay> displays() {
		Map<Identifier, JsonObject> recipes = new HashMap<>();
		for (RecipeHolder<?> holder : server.getRecipeManager().getRecipes()) {
			String type = String.valueOf(BuiltInRegistries.RECIPE_TYPE.getKey(holder.value().getType()));
			if (Station.ALL.stream().anyMatch(station -> station.recipeType().equals(type))) {
				Recipe.DIRECT_CODEC.encodeStart(ops, holder.value())
					.ifSuccess(json -> recipes.put(holder.id().identifier(), json.getAsJsonObject()));
			}
		}
		recipes.values().stream().filter(recipe -> type(recipe).equals("brewinandchewin:keg_pouring"))
			.forEach(recipe -> fluidId(recipe.getAsJsonObject("fluid")).ifPresent(fluid ->
				poured.computeIfAbsent(fluid, key -> EntryIngredient.builder()).addAll(stack(recipe.get("output")))));

		List<StationDisplay> displays = new ArrayList<>();
		recipes.forEach((id, recipe) -> {
			try {
				display(id, recipe).ifPresent(displays::add);
			} catch (RuntimeException e) {
				// One recipe in an unknown shape shouldn't hide the rest.
				PackCompat.LOGGER.warn("Can't show recipe {} in REI", id, e);
			}
		});
		return displays;
	}

	private Optional<StationDisplay> display(Identifier id, JsonObject recipe) {
		List<EntryIngredient> inputs = inputs(recipe);
		List<EntryIngredient> outputs = outputs(recipe);
		if (inputs.isEmpty() || outputs.isEmpty()) {
			return Optional.empty();
		}
		return Station.ALL.stream().filter(station -> station.recipeType().equals(type(recipe))).findFirst()
			.map(station -> new StationDisplay(station.name(), inputs, outputs, Optional.of(id), note(recipe)));
	}

	private List<EntryIngredient> inputs(JsonObject recipe) {
		List<EntryIngredient> inputs = new ArrayList<>();
		for (String field : List.of("base_fluid", "fluid")) {
			if (recipe.has(field)) {
				inputs.add(fluid(recipe.getAsJsonObject(field)));
			}
		}
		if (recipe.has("ingredients")) {
			recipe.getAsJsonArray("ingredients").forEach(json -> inputs.add(ingredient(json)));
		}
		if (recipe.has("tool")) {
			inputs.add(ingredient(recipe.get("tool")));
		}
		if (recipe.has("container")) {
			inputs.add(stack(recipe.get("container")));
		}
		inputs.removeIf(EntryIngredient::isEmpty);
		return inputs;
	}

	private List<EntryIngredient> outputs(JsonObject recipe) {
		List<EntryIngredient> outputs = new ArrayList<>();
		for (String field : List.of("result", "result_item", "result_fluid", "output")) {
			JsonElement result = recipe.get(field);
			if (result == null) {
				continue;
			}
			if (result.isJsonArray()) {
				// Later entries are chances of a second helping.
				outputs.add(stack(result.getAsJsonArray().get(0).getAsJsonObject().get("item")));
			} else if (field.equals("result_fluid") || result.getAsJsonObject().has("fluid")) {
				JsonObject fluid = result.getAsJsonObject();
				outputs.add(fluid(fluid));
				fluidId(fluid).map(poured::get).map(EntryIngredient.Builder::build).ifPresent(outputs::add);
			} else {
				outputs.add(stack(result));
			}
		}
		outputs.removeIf(EntryIngredient::isEmpty);
		return outputs;
	}

	private static Component note(JsonObject recipe) {
		List<Component> parts = new ArrayList<>();
		for (String field : List.of("fermenting_time", "cookingtime")) {
			if (recipe.has(field)) {
				int seconds = recipe.get(field).getAsInt() / 20;
				parts.add(Component.literal("%d:%02d".formatted(seconds / 60, seconds % 60)));
			}
		}
		if (type(recipe).equals("brewinandchewin:fermenting") && !recipe.has("fermenting_time")) {
			parts.add(Component.literal("8:00"));
		}
		if (recipe.has("temperature")) {
			parts.add(Component.translatable("rei.splitty_pack_compat.temperature." + recipe.get("temperature").getAsString()));
		}
		return parts.stream().reduce((a, b) -> a.copy().append(", ").append(b)).orElse(Component.empty());
	}

	private EntryIngredient ingredient(JsonElement json) {
		return Ingredient.CODEC.parse(ops, json).result().map(EntryIngredients::ofIngredient).orElse(EntryIngredient.empty());
	}

	private EntryIngredient stack(JsonElement json) {
		if (json.isJsonPrimitive()) {
			return ingredient(json);
		}
		return ItemStack.CODEC.parse(ops, json).result().map(EntryIngredients::of).orElse(EntryIngredient.empty());
	}

	/** Reads {@code {id, amount}}, {@code {fluid, amount}} or {@code {ingredient: {fluid or tag}, amount}}. */
	private static EntryIngredient fluid(JsonObject amounted) {
		long droplets = amounted.get("amount").getAsLong() * DROPLETS_PER_MILLIBUCKET;
		JsonObject json = amounted.has("ingredient") ? amounted.getAsJsonObject("ingredient") : amounted;
		if (json.has("tag")) {
			Identifier tag = Identifier.parse(json.get("tag").getAsString().replace("#", ""));
			EntryIngredient.Builder fluids = EntryIngredient.builder();
			BuiltInRegistries.FLUID.getTagOrEmpty(TagKey.create(Registries.FLUID, tag)).forEach(holder -> {
				if (holder.value().isSource(holder.value().defaultFluidState())) {
					fluids.addAll(EntryIngredients.of(holder.value(), droplets));
				}
			});
			return fluids.build();
		}
		Fluid fluid = BuiltInRegistries.FLUID.getValue(Identifier.parse(fluidId(json).orElseThrow()));
		return EntryIngredients.of(fluid, droplets);
	}

	private static Optional<String> fluidId(JsonObject json) {
		JsonElement id = json.has("fluid") ? json.get("fluid") : json.get("id");
		return Optional.ofNullable(id).map(JsonElement::getAsString);
	}

	private static String type(JsonObject recipe) {
		return recipe.get("type").getAsString();
	}
}
