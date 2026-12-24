package alabaster.crabbersdelight.client.rei;

import java.util.List;

import alabaster.crabbersdelight.CrabbersDelight;
import alabaster.crabbersdelight.ModItems;
import alabaster.crabbersdelight.ModTags;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/** Shows what crab traps catch, taken from the tags in {@code crab_trap_results}. */
public class CrabbersReiPlugin implements REIClientPlugin {
	@Override
	public void registerCategories(CategoryRegistry registry) {
		registry.add(new CrabTrapCategory());
		registry.addWorkstations(CrabTrapDisplay.CATEGORY, EntryStacks.of(ModItems.CRAB_TRAP));
	}

	@Override
	public void registerDisplays(DisplayRegistry registry) {
		add(registry, List.of(), "minecraft/no_bait");
		for (Holder<Item> bait : BuiltInRegistries.ITEM.getTagOrEmpty(ModTags.CRAB_TRAP_BAIT)) {
			Identifier id = BuiltInRegistries.ITEM.getKey(bait.value());
			add(registry, List.of(EntryIngredients.of(bait.value())), id.getNamespace() + "/" + id.getPath());
		}
	}

	private static void add(DisplayRegistry registry, List<EntryIngredient> bait, String results) {
		TagKey<Item> tag = TagKey.create(Registries.ITEM, CrabbersDelight.id("crab_trap_results/" + results));
		List<EntryIngredient> items = BuiltInRegistries.ITEM.get(tag).stream().flatMap(named -> named.stream())
				.map(item -> EntryIngredients.of(item.value())).toList();
		if (!items.isEmpty()) {
			registry.add(new CrabTrapDisplay(bait, items));
		}
	}
}
