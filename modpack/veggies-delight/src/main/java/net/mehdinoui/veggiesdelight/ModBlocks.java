package net.mehdinoui.veggiesdelight;

import java.util.function.Function;

import net.mehdinoui.veggiesdelight.block.CarrotCakeBlock;
import net.mehdinoui.veggiesdelight.block.LasagnaPanBlock;
import net.mehdinoui.veggiesdelight.block.MatureDandelionBlock;
import net.mehdinoui.veggiesdelight.block.PizzaBlock;
import net.mehdinoui.veggiesdelight.block.ShortCropBlock;
import net.mehdinoui.veggiesdelight.block.StuffedBellpeppersBlock;
import net.mehdinoui.veggiesdelight.block.TallCropBlock;
import net.mehdinoui.veggiesdelight.block.WildVegetableBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import vectorwing.farmersdelight.common.block.PieBlock;

public final class ModBlocks {
	public static final Block BELLPEPPER_CRATE = crate("bellpepper_crate");
	public static final Block BROCCOLI_CRATE = crate("broccoli_crate");
	public static final Block CAULIFLOWER_CRATE = crate("cauliflower_crate");
	public static final Block GARLIC_CRATE = crate("garlic_crate");
	public static final Block SWEET_POTATO_CRATE = crate("sweet_potato_crate");
	public static final Block TURNIP_CRATE = crate("turnip_crate");
	public static final Block ZUCCHINI_CRATE = crate("zucchini_crate");

	// Bell peppers and zucchinis regrow after being picked, the rest is broken to harvest.
	public static final Block BELLPEPPER_CROP = crop("bellpepper_crop",
			p -> new TallCropBlock(p, () -> ModItems.BELLPEPPER_SEEDS, () -> ModItems.BELLPEPPER));
	public static final Block BROCCOLI_CROP = crop("broccoli_crop", p -> new ShortCropBlock(p, () -> ModItems.BROCCOLI_SEEDS));
	public static final Block CAULIFLOWER_CROP = crop("cauliflower_crop",
			p -> new TallCropBlock(p, () -> ModItems.CAULIFLOWER_SEEDS, null));
	public static final Block GARLIC_CROP = crop("garlic_crop", p -> new ShortCropBlock(p, () -> ModItems.GARLIC_CLOVE));
	public static final Block SWEET_POTATO_CROP = crop("sweet_potato_crop", p -> new ShortCropBlock(p, () -> ModItems.SWEET_POTATO));
	public static final Block TURNIP_CROP = crop("turnip_crop", p -> new ShortCropBlock(p, () -> ModItems.TURNIP_SEEDS));
	public static final Block ZUCCHINI_CROP = crop("zucchini_crop",
			p -> new TallCropBlock(p, () -> ModItems.ZUCCHINI_SEEDS, () -> ModItems.ZUCCHINI));

	public static final Block VEGAN_PIZZA = pastry("vegan_pizza", p -> new PizzaBlock(p, () -> ModItems.VEGAN_PIZZA_SLICE));
	public static final Block SWEET_POTATO_PIE = pastry("sweet_potato_pie", p -> new PieBlock(p, () -> ModItems.SWEET_POTATO_PIE_SLICE));
	public static final Block BEETROOT_BROWNIE_TRAY = pastry("beetroot_brownie_tray", p -> new PieBlock(p, () -> ModItems.BEETROOT_BROWNIE));
	public static final Block CARROT_CAKE = pastry("carrot_cake", CarrotCakeBlock::new);
	public static final Block STUFFED_BELLPEPPERS_BLOCK = pastry("stuffed_bellpeppers_block",
			p -> new StuffedBellpeppersBlock(p, () -> ModItems.STUFFED_BELLPEPPER, true));
	public static final Block ZUCCHINI_QUICHE = pastry("zucchini_quiche", p -> new PieBlock(p, () -> ModItems.ZUCCHINI_QUICHE_SLICE));
	public static final Block LASAGNA_PAN = pastry("lasagna_pan", p -> new LasagnaPanBlock(p, () -> ModItems.LASAGNA_SLICE, true));

	public static final Block WILD_BELLPEPPERS = wild("wild_bellpeppers", true);
	public static final Block MATURE_DANDELION = register("mature_dandelion", MatureDandelionBlock::new,
			Properties.ofFullCopy(Blocks.DANDELION).noCollision().noOcclusion());
	public static final Block WILD_BROCCOLI = wild("wild_broccoli", false);
	public static final Block WILD_CAULIFLOWERS = wild("wild_cauliflowers", false);
	public static final Block WILD_GARLIC = wild("wild_garlic", false);
	public static final Block WILD_SWEET_POTATOES = wild("wild_sweet_potatoes", false);
	public static final Block WILD_TURNIPS = wild("wild_turnips", true);
	public static final Block WILD_ZUCCHINIS = wild("wild_zucchinis", false);

	private ModBlocks() {
	}

	static void init() {
	}

	private static Block register(String name, Function<Properties, Block> factory, Properties properties) {
		Identifier id = VeggiesDelight.id(name);
		return Registry.register(BuiltInRegistries.BLOCK, id,
				factory.apply(properties.setId(ResourceKey.create(Registries.BLOCK, id))));
	}

	private static Block crate(String name) {
		return register(name, Block::new, Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(2.0F, 3.0F).sound(SoundType.WOOD));
	}

	private static Block crop(String name, Function<Properties, Block> factory) {
		// Wheat picks its map colour from its own age property.
		return register(name, factory, Properties.ofFullCopy(Blocks.WHEAT).mapColor(MapColor.PLANT).noOcclusion().noCollision());
	}

	private static Block pastry(String name, Function<Properties, Block> factory) {
		return register(name, factory, Properties.ofFullCopy(Blocks.CAKE));
	}

	private static Block wild(String name, boolean growsOnSand) {
		return register(name, p -> new WildVegetableBlock(p, growsOnSand),
				Properties.ofFullCopy(Blocks.ALLIUM).noCollision().noOcclusion());
	}
}
