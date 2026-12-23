package krelox.corndelight.block;

import krelox.corndelight.item.CornDelightItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.BonemealSource;

/** A crop that grows a second block on top once the lower half reaches age 4. */
public class CornCropBlock extends CropBlock {
	public static final BooleanProperty UPPER = BooleanProperty.create("upper");
	private static final int GROW_UPPER_AGE = 4;
	private static final VoxelShape[] SHAPES = Block.boxes(7, age -> Block.column(16.0, 0.0, Math.min(16, 4 + age * 4)));
	private static final VoxelShape[] UPPER_SHAPES = Block.boxes(7,
			age -> Block.column(16.0, 0.0, new int[] {4, 6, 8, 12, 14, 14, 14, 14}[age]));

	public CornCropBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0).setValue(UPPER, false));
	}

	@Override
	protected ItemLike getBaseSeedId() {
		return CornDelightItems.CORN_SEEDS;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE, UPPER);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return (state.getValue(UPPER) ? UPPER_SHAPES : SHAPES)[this.getAge(state)];
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		BlockState below = level.getBlockState(pos.below());
		if (state.getValue(UPPER) && below.is(this)) {
			return !below.getValue(UPPER)
					&& (hasSufficientLight(level, pos) || level.canSeeSky(pos))
					&& this.getAge(below) >= GROW_UPPER_AGE;
		}

		return super.canSurvive(state, level, pos);
	}

	@Override
	protected boolean isRandomlyTicking(BlockState state) {
		return !state.getValue(UPPER) || !this.isMaxAge(state);
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		int age = this.getAge(state);
		int chance = (int) (25.0F / getGrowthSpeed(this, level, pos)) + 1;
		if (level.getRawBrightness(pos, 0) >= 9 && age < this.getMaxAge() && random.nextInt(chance) == 0) {
			level.setBlock(pos, state.setValue(AGE, age + 1), 2);
		}

		if (!state.getValue(UPPER) && age >= GROW_UPPER_AGE && random.nextInt(chance) == 0 && this.canGrowUpper(level, pos)) {
			level.setBlockAndUpdate(pos.above(), this.defaultBlockState().setValue(UPPER, true));
		}
	}

	private boolean canGrowUpper(LevelReader level, BlockPos pos) {
		return level.isEmptyBlock(pos.above())
				&& this.defaultBlockState().setValue(UPPER, true).canSurvive(level, pos.above());
	}

	@Override
	public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
		if (!this.isMaxAge(state)) {
			return true;
		}

		if (state.getValue(UPPER)) {
			return false;
		}

		BlockState above = level.getBlockState(pos.above());
		return above.is(this) ? !this.isMaxAge(above) : this.canGrowUpper(level, pos);
	}

	/** Growth left over once the lower half is mature carries on into the upper half. */
	@Override
	public void growCrops(Level level, BlockPos pos, BlockState state) {
		int growth = this.getAge(state) + this.getBonemealAgeIncrease(level);
		level.setBlockAndUpdate(pos, state.setValue(AGE, Math.min(growth, this.getMaxAge())));
		int remaining = growth - this.getMaxAge() - 1;
		if (state.getValue(UPPER) || remaining < 0) {
			return;
		}

		BlockState above = level.getBlockState(pos.above());
		if (above.is(this)) {
			if (!this.isMaxAge(above)) {
				this.growCrops(level, pos.above(), above);
			}
		} else if (this.canGrowUpper(level, pos)) {
			level.setBlockAndUpdate(pos.above(), this.defaultBlockState().setValue(UPPER, true).setValue(AGE, remaining));
		}
	}
}
