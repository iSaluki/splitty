package net.mehdinoui.veggiesdelight;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import com.mojang.datafixers.util.Pair;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBiomeTags;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;

/** Wild vegetable patches and the village depot houses. */
final class ModWorld {
	private ModWorld() {
	}

	static void init() {
		patch("patch_mature_dandelion", temperate(0.4F, 0.9F));
		patch("patch_wild_broccoli", temperate(0.4F, 0.7F));
		patch("patch_wild_cauliflowers", temperate(0.2F, 0.69F));
		patch("patch_wild_garlic", temperate(0.3F, 0.8F));
		patch("patch_wild_sweet_potatoes", temperate(0.2F, 0.6F));
		patch("patch_wild_bellpeppers", biome -> biome.hasTag(ConventionalBiomeTags.IS_HOT_OVERWORLD)
				&& !biome.hasTag(ConventionalBiomeTags.IS_WET));
		patch("patch_wild_zucchinis", biome -> biome.hasTag(ConventionalBiomeTags.IS_HOT_OVERWORLD));
		patch("patch_wild_turnips", biome -> biome.hasTag(BiomeTags.IS_BEACH));
		ServerLifecycleEvents.SERVER_STARTING.register(ModWorld::addVillageHouses);
	}

	private static void patch(String name, Predicate<BiomeSelectionContext> biomes) {
		BiomeModifications.addFeature(biomes, GenerationStep.Decoration.VEGETAL_DECORATION,
				ResourceKey.create(Registries.PLACED_FEATURE, VeggiesDelight.id(name)));
	}

	private static Predicate<BiomeSelectionContext> temperate(float min, float max) {
		return biome -> {
			float temperature = biome.getBiome().getBaseTemperature();
			return temperature >= min && temperature <= max && biome.hasTag(BiomeTags.IS_OVERWORLD)
					&& biome.getBiomeKey() != Biomes.LUSH_CAVES && biome.getBiomeKey() != Biomes.MUSHROOM_FIELDS;
		};
	}

	private static void addVillageHouses(MinecraftServer server) {
		addHouse(server, "plains", 4);
		addHouse(server, "snowy", 5);
		addHouse(server, "taiga", 4);
		addHouse(server, "savanna", 4);
		addHouse(server, "desert", 4);
	}

	private static void addHouse(MinecraftServer server, String village, int weight) {
		Registry<StructureTemplatePool> pools = server.registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL);
		StructureTemplatePool pool = pools.getValue(Identifier.withDefaultNamespace("village/" + village + "/houses"));
		if (pool == null) {
			return;
		}
		Holder<StructureProcessorList> noProcessors = server.registryAccess().lookupOrThrow(Registries.PROCESSOR_LIST)
				.getOrThrow(ResourceKey.create(Registries.PROCESSOR_LIST, Identifier.withDefaultNamespace("empty")));
		StructurePoolElement house = SinglePoolElement
				.single(VeggiesDelight.MOD_ID + ":village/houses/" + village + "_depot_house", noProcessors)
				.apply(StructureTemplatePool.Projection.RIGID);
		for (int i = 0; i < weight; i++) {
			pool.templates.add(house);
		}
		List<Pair<StructurePoolElement, Integer>> entries = new ArrayList<>(pool.rawTemplates);
		entries.add(Pair.of(house, weight));
		pool.rawTemplates = entries;
	}
}
