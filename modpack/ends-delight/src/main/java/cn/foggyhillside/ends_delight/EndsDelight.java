package cn.foggyhillside.ends_delight;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.levelgen.GenerationStep;

import cn.foggyhillside.ends_delight.block.entity.EndStoveBlockEntity;

public final class EndsDelight implements ModInitializer {
	public static final String MOD_ID = "ends_delight";

	public static final BlockEntityType<EndStoveBlockEntity> END_STOVE = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE, id("end_stove"),
			FabricBlockEntityTypeBuilder.create(EndStoveBlockEntity::new, ModBlocks.END_STOVE).build());

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModConfig.init();
		ModBlocks.init();
		ModItems.init();
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("ends_delight_tab"), FabricCreativeModeTab.builder()
				.icon(() -> new ItemStack(ModItems.BUBBLE_TEA))
				.title(Component.translatable("itemGroup.ends_delight"))
				.displayItems((params, output) -> {
					for (Item item : TAB_ITEMS) {
						output.accept(item);
					}
				})
				.build());
		BiomeModifications.addFeature(BiomeSelectors.tag(TagKey.create(Registries.BIOME, id("chorus_succulent"))),
				GenerationStep.Decoration.VEGETAL_DECORATION,
				ResourceKey.create(Registries.PLACED_FEATURE, id("chorus_succulent")));
		MobLoot.init();
	}

	private static final Item[] TAB_ITEMS = {
			ModItems.END_STOVE, ModItems.CHORUS_FRUIT_CRATE, ModItems.END_STONE_KNIFE, ModItems.PURPUR_KNIFE,
			ModItems.DRAGON_EGG_SHELL_KNIFE, ModItems.DRAGON_TOOTH_KNIFE, ModItems.ENDER_PEARL_GRAIN,
			ModItems.CHORUS_FRUIT_GRAIN, ModItems.CHORUS_SUCCULENT, ModItems.DRIED_CHORUS_FLOWER,
			ModItems.DRAGON_TOOTH, ModItems.NON_HATCHABLE_DRAGON_EGG, ModItems.HALF_DRAGON_EGG_SHELL,
			ModItems.LIQUID_DRAGON_EGG, ModItems.FRIED_DRAGON_EGG, ModItems.SHULKER_MEAT, ModItems.SHULKER_MEAT_SLICE,
			ModItems.ROASTED_SHULKER_MEAT, ModItems.ROASTED_SHULKER_MEAT_SLICE, ModItems.DRAGON_LEG,
			ModItems.SMOKED_DRAGON_LEG, ModItems.RAW_DRAGON_MEAT, ModItems.ROASTED_DRAGON_MEAT,
			ModItems.RAW_DRAGON_MEAT_CUTS, ModItems.ROASTED_DRAGON_MEAT_CUTS, ModItems.RAW_ENDERMITE_MEAT,
			ModItems.DRIED_ENDERMITE_MEAT, ModItems.ENDERMAN_GRISTLE, ModItems.CHORUS_SAUCE,
			ModItems.SHULKER_OMELETTE_MIXTURE, ModItems.SHULKER_OMELETTE, ModItems.RAW_ENDER_SAUSAGE,
			ModItems.ENDER_SAUSAGE, ModItems.ENDER_BAMBOO_RICE, ModItems.STUFFED_RICE_CAKE, ModItems.CHORUS_FLOWER_PIE,
			ModItems.CHORUS_COOKIE, ModItems.CHORUS_FRUIT_POPSICLE, ModItems.CHORUS_FRUIT_MILK_TEA,
			ModItems.BUBBLE_TEA, ModItems.CHORUS_FRUIT_WINE, ModItems.DRAGON_BREATH_SODA, ModItems.CHORUS_FLOWER_TEA,
			ModItems.CHORUS_FRUIT_PIE, ModItems.CHORUS_FRUIT_PIE_SLICE, ModItems.ENDER_CONGEE,
			ModItems.DRAGON_BREATH_AND_CHORUS_SOUP, ModItems.SHULKER_SOUP, ModItems.ENDER_NOODLE,
			ModItems.ENDERMAN_GRISTLE_STEW, ModItems.STIR_FRIED_SHULKER_MEAT, ModItems.ROASTED_DRAGON_STEAK,
			ModItems.END_MIXED_SALAD, ModItems.ASSORTED_SALAD, ModItems.END_BARBECUE_STICK, ModItems.DRAGON_LEG_BLOCK,
			ModItems.DRAGON_LEG_WITH_SAUCE, ModItems.STEAMED_DRAGON_EGG_BLOCK, ModItems.STEAMED_DRAGON_EGG,
			ModItems.DRAGON_MEAT_STEW_BLOCK, ModItems.DRAGON_MEAT_STEW, ModItems.GRILLED_SHULKER_BLOCK,
			ModItems.GRILLED_SHULKER
	};
}
