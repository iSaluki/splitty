package net.mehdinoui.veggiesdelight.block;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import vectorwing.farmersdelight.common.block.FeastBlock;

/** Three stuffed bell peppers on a plate. */
public class StuffedBellpeppersBlock extends FeastBlock {
	public static final IntegerProperty SERVINGS = IntegerProperty.create("servings", 0, 3);
	private static final VoxelShape PLATE = box(1.0, 0.0, 1.0, 15.0, 2.0, 15.0);
	private static final VoxelShape FILLED = box(1.0, 0.0, 1.0, 15.0, 7.0, 15.0);

	public StuffedBellpeppersBlock(Properties properties, Supplier<Item> serving, boolean hasLeftovers) {
		super(properties, serving, hasLeftovers);
	}

	@Override
	public IntegerProperty getServingsProperty() {
		return SERVINGS;
	}

	@Override
	public int getMaxServings() {
		return 3;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.getValue(SERVINGS) == 0 ? PLATE : FILLED;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, SERVINGS);
	}
}
