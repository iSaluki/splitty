package io.github.isaluki.splitty.packcompat.plates;

import com.github.cargocats.block.EmptyPlatedFoodBlock;
import com.github.cargocats.block.EmptySmallPlatedFoodBlock;
import com.github.cargocats.block.FoodBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Where Display Delight's plates and food go, and how far they sink to rest on what's below them. */
public final class PlatePlacement {
	/** Stays in the block below, so one check of the block above is enough to find a lowered plate. */
	private static final double MAX_DROP = 15 / 16.0;

	private PlatePlacement() {
	}

	/** How far the plate or food at {@code pos} has to drop to touch the block below, from 0 to 15/16. */
	public static double drop(BlockGetter level, BlockPos pos) {
		BlockPos belowPos = pos.below();
		BlockState below = level.getBlockState(belowPos);
		double top;
		if (below.getBlock() instanceof EmptyPlatedFoodBlock) {
			// Empty plates are thinner than their hitbox.
			top = 2 / 16.0 - drop(level, belowPos);
		} else if (below.getBlock() instanceof EmptySmallPlatedFoodBlock) {
			top = 1 / 16.0 - drop(level, belowPos);
		} else {
			VoxelShape shape = below.getCollisionShape(level, belowPos, CollisionContext.empty());
			if (shape.isEmpty()) {
				return 0;
			}
			top = shape.max(Direction.Axis.Y);
		}
		return Math.clamp(1 - top, 0, MAX_DROP);
	}

	/**
	 * Clicking the side of a thin block such as a fence would put the plate next to it, on the ground or nowhere.
	 * A click on the upper half, or one with nothing to stand on beside it, goes on top instead.
	 */
	public static BlockHitResult redirect(Level level, BlockHitResult hit) {
		Direction side = hit.getDirection();
		if (side.getAxis().isVertical()) {
			return hit;
		}
		BlockPos pos = hit.getBlockPos();
		BlockState clicked = level.getBlockState(pos);
		if (clicked.canBeReplaced() || clicked.getBlock() instanceof FoodBlock
			|| clicked.getCollisionShape(level, pos).isEmpty() || clicked.isFaceSturdy(level, pos, side)
			|| !level.getBlockState(pos.above()).isAir()) {
			return hit;
		}
		boolean upperHalf = hit.getLocation().y - pos.getY() >= 0.5;
		if (!upperHalf && !level.getBlockState(pos.relative(side).below()).isAir()) {
			return hit;
		}
		return new BlockHitResult(new Vec3(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5), Direction.UP, pos, false);
	}
}
