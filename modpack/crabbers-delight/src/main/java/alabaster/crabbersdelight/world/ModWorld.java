package alabaster.crabbersdelight.world;

import java.util.function.Predicate;

import alabaster.crabbersdelight.CrabbersDelight;
import alabaster.crabbersdelight.ModEntities;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;

public final class ModWorld {
	private ModWorld() {
	}

	public static void init() {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, CrabbersDelight.id("wormy_dirt"), WormyDirtFeature.CODEC);
		Registry.register(BuiltInRegistries.BLOCK_STATE_PROVIDER_TYPE, CrabbersDelight.id("random_seashell"),
				RandomSeashellProvider.CODEC);

		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.MANGROVE_SWAMP, Biomes.SWAMP, Biomes.BEACH,
				Biomes.STONY_SHORE, Biomes.SNOWY_BEACH), MobCategory.CREATURE, ModEntities.CRAB, 10, 2, 3);
		addFeature("seashells_placed", GenerationStep.Decoration.VEGETAL_DECORATION, BiomeSelectors.includeByKey(Biomes.BEACH));
		addFeature("seashells_placed_underwater", GenerationStep.Decoration.VEGETAL_DECORATION, BiomeSelectors.includeByKey(
				Biomes.OCEAN, Biomes.WARM_OCEAN, Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN));
		addFeature("wormy_dirt_placed", GenerationStep.Decoration.UNDERGROUND_ORES, BiomeSelectors.foundInOverworld());
	}

	private static void addFeature(String name, GenerationStep.Decoration step, Predicate<BiomeSelectionContext> biomes) {
		BiomeModifications.addFeature(biomes, step, ResourceKey.create(Registries.PLACED_FEATURE, CrabbersDelight.id(name)));
	}
}
