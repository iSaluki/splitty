package cn.foggyhillside.ends_delight.block;

import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Up to three per block. Bone meal fills up those growing on end stone. */
public class ChorusSucculentBlock extends VegetationBlock implements BonemealableBlock {
	public static final IntegerProperty SUCCULENT = IntegerProperty.create("succulent", 1, 3);
	private static final VoxelShape[] SHAPES = {
			Block.box(6.0, 0.0, 6.0, 10.0, 6.0, 10.0),
			Block.box(3.0, 0.0, 3.0, 13.0, 6.0, 13.0),
			Block.box(2.0, 0.0, 2.0, 14.0, 6.0, 14.0)
	};

	public ChorusSucculentBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(SUCCULENT, 1));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(SUCCULENT);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = context.getLevel().getBlockState(context.getClickedPos());
		if (state.is(this)) {
			return state.setValue(SUCCULENT, Math.min(3, state.getValue(SUCCULENT) + 1));
		}
		return super.getStateForPlacement(context);
	}

	@Override
	protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
		return !context.isSecondaryUseActive() && context.getItemInHand().is(asItem()) && state.getValue(SUCCULENT) < 3
				|| super.canBeReplaced(state, context);
	}

	@Override
	protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
		return !state.getCollisionShape(level, pos).getFaceShape(Direction.UP).isEmpty()
				|| state.isFaceSturdy(level, pos, Direction.UP);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPES[state.getValue(SUCCULENT) - 1];
	}

	@Override
	protected boolean isPathfindable(BlockState state, PathComputationType type) {
		return false;
	}

	@Override
	public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
		return state.getValue(SUCCULENT) < 3 && level.getBlockState(pos.below()).is(ConventionalBlockTags.END_STONES);
	}

	@Override
	public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
		return true;
	}

	@Override
	public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
		level.setBlock(pos, state.setValue(SUCCULENT, 3), Block.UPDATE_ALL);
	}
}
