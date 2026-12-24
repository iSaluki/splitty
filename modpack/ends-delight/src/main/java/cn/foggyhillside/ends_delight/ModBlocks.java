package cn.foggyhillside.ends_delight;

import java.util.function.Function;

import cn.foggyhillside.ends_delight.block.ChorusFruitPieBlock;
import cn.foggyhillside.ends_delight.block.ChorusSucculentBlock;
import cn.foggyhillside.ends_delight.block.DragonEggFeastBlock;
import cn.foggyhillside.ends_delight.block.DragonLegBlock;
import cn.foggyhillside.ends_delight.block.EndStoveBlock;
import cn.foggyhillside.ends_delight.block.GrilledShulkerBlock;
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
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
	public static final Block CHORUS_FRUIT_PIE = register("chorus_fruit_pie",
			p -> new ChorusFruitPieBlock(p, () -> ModItems.CHORUS_FRUIT_PIE_SLICE), Properties.ofFullCopy(Blocks.CAKE));
	public static final Block CHORUS_SUCCULENT = register("chorus_succulent", ChorusSucculentBlock::new,
			Properties.of().strength(0.0F, 0.0F).mapColor(MapColor.COLOR_PURPLE)
					.lightLevel(state -> 1 + 2 * state.getValue(ChorusSucculentBlock.SUCCULENT))
					.sound(SoundType.FUNGUS).noOcclusion().pushReaction(PushReaction.POPPED));
	public static final Block STEAMED_DRAGON_EGG_BLOCK = register("steamed_dragon_egg_block",
			p -> new DragonEggFeastBlock(p, () -> ModItems.STEAMED_DRAGON_EGG), Properties.ofFullCopy(Blocks.DRAGON_EGG));
	public static final Block DRAGON_MEAT_STEW_BLOCK = register("dragon_meat_stew_block",
			p -> new DragonEggFeastBlock(p, () -> ModItems.DRAGON_MEAT_STEW), Properties.ofFullCopy(Blocks.DRAGON_EGG));
	public static final Block GRILLED_SHULKER_BLOCK = register("grilled_shulker_block",
			p -> new GrilledShulkerBlock(p, () -> ModItems.GRILLED_SHULKER), Properties.ofFullCopy(Blocks.SHULKER_BOX));
	public static final Block END_STOVE = register("end_stove", EndStoveBlock::new,
			Properties.ofFullCopy(Blocks.BRICKS).lightLevel(state -> state.getValue(EndStoveBlock.LIT) ? 13 : 0));
	public static final Block DRAGON_LEG_BLOCK = register("dragon_leg_with_sauce_block", DragonLegBlock::new,
			Properties.ofFullCopy(Blocks.CAKE).pushReaction(PushReaction.POPPED));
	public static final Block CHORUS_FRUIT_CRATE = register("chorus_fruit_crate", Block::new,
			Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(2.0F, 3.0F).sound(SoundType.WOOD));

	private ModBlocks() {
	}

	static void init() {
	}

	private static Block register(String name, Function<Properties, Block> factory, Properties properties) {
		Identifier id = EndsDelight.id(name);
		return Registry.register(BuiltInRegistries.BLOCK, id,
				factory.apply(properties.setId(ResourceKey.create(Registries.BLOCK, id))));
	}
}
