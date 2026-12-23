package krelox.corndelight.block;

import java.util.function.Function;

import krelox.corndelight.CornDelight;
import krelox.corndelight.item.CornDelightItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import vectorwing.farmersdelight.common.block.FeastBlock;
import vectorwing.farmersdelight.common.block.WildCropBlock;

public class CornDelightBlocks {
	public static final Block CORN_CROP = register("corn_crop", CornCropBlock::new, Properties.ofFullCopy(Blocks.WHEAT));
	public static final Block WILD_CORN = register("wild_corn",
			properties -> new WildCropBlock(MobEffects.SATURATION, 8, properties), Properties.ofFullCopy(Blocks.TALL_GRASS));
	public static final Block CORN_CRATE = register("corn_crate", Block::new,
			Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(2.0F, 3.0F).sound(SoundType.WOOD));
	public static final Block CORN_KERNEL_BAG = register("corn_kernel_bag", Block::new, Properties.ofFullCopy(Blocks.WOOL.white()));
	public static final Block NACHOS_BLOCK = register("nachos_block", NachosBlock::new, Properties.ofFullCopy(Blocks.CAKE));
	public static final Block POPCORN_BOX = register("popcorn_box", PopcornBoxBlock::new, Properties.ofFullCopy(Blocks.WOOL.yellow()));

	private static Block register(String name, Function<Properties, Block> factory, Properties properties) {
		Identifier id = CornDelight.id(name);
		return Registry.register(BuiltInRegistries.BLOCK, id, factory.apply(properties.setId(ResourceKey.create(Registries.BLOCK, id))));
	}

	public static void registerBlocks() {
	}

	private static class NachosBlock extends FeastBlock {
		private static final VoxelShape PLATE_SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 2.0, 15.0);
		private static final VoxelShape NACHOS_SHAPE = Shapes.or(PLATE_SHAPE, Block.box(2.0, 2.0, 2.0, 14.0, 5.0, 14.0));

		NachosBlock(Properties properties) {
			super(properties, () -> CornDelightItems.NACHOS_BOWL, true);
		}

		@Override
		public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
			return state.getValue(SERVINGS) == 0 ? PLATE_SHAPE : NACHOS_SHAPE;
		}
	}
}
