package krelox.corndelight;

import krelox.corndelight.block.CornDelightBlocks;
import krelox.corndelight.item.CornDelightItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.GenerationStep;

public class CornDelight implements ModInitializer {
	public static final String MODID = "corndelight";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MODID, path);
	}

	@Override
	public void onInitialize() {
		CornDelightBlocks.registerBlocks();
		CornDelightItems.registerItems();

		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("corn_delight"), FabricCreativeModeTab.builder()
				.title(Component.translatable("itemGroup.corndelight"))
				.icon(() -> new ItemStack(CornDelightItems.CORN))
				.displayItems((displayContext, entries) -> CornDelightItems.ITEMS.forEach(entries::accept))
				.build());

		BiomeModifications.addFeature(
				context -> context.getBiome().getBaseTemperature() > 0.0F && context.getBiome().getBaseTemperature() <= 1.0F,
				GenerationStep.Decoration.VEGETAL_DECORATION,
				ResourceKey.create(Registries.PLACED_FEATURE, id("patch_wild_corn")));
	}
}
