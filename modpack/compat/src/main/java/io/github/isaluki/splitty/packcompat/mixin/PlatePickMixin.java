package io.github.isaluki.splitty.packcompat.mixin;

import com.github.cargocats.block.FoodBlock;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.isaluki.splitty.packcompat.plates.PlatePlacement;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Lets the crosshair hit a lowered plate from the side. The game only tests a block's shape when the line of sight
 * passes through that block's own space, and a lowered plate is mostly in the space below.
 */
@Mixin(Entity.class)
abstract class PlatePickMixin {
	@Shadow
	public abstract Level level();

	@Shadow
	public abstract Vec3 getEyePosition(float partialTick);

	@Shadow
	public abstract Vec3 getViewVector(float partialTick);

	@ModifyReturnValue(method = "pick", at = @At("RETURN"))
	private HitResult splittyPackCompat$hitLoweredPlates(HitResult result, double distance, float partialTick, boolean fluids) {
		Level level = level();
		if (!level.isClientSide()) {
			return result;
		}
		Vec3 from = getEyePosition(partialTick);
		Vec3 to = result.getType() == HitResult.Type.MISS
			? from.add(getViewVector(partialTick).scale(distance)) : result.getLocation();
		BlockHitResult plate = BlockGetter.traverseBlocks(from, to, level,
			(world, pos) -> splittyPackCompat$clipPlateAbove(world, pos, from, to), world -> null);
		return splittyPackCompat$withinReach(level, plate != null ? plate : result);
	}

	private static @Nullable BlockHitResult splittyPackCompat$clipPlateAbove(Level level, BlockPos pos, Vec3 from, Vec3 to) {
		BlockPos above = pos.above();
		BlockState state = level.getBlockState(above);
		if (!(state.getBlock() instanceof FoodBlock) || PlatePlacement.drop(level, above) == 0) {
			return null;
		}
		return state.getShape(level, above).clip(from, to, above);
	}

	/** The server ignores clicks more than a block from the centre of the block they're for. */
	private static HitResult splittyPackCompat$withinReach(Level level, HitResult result) {
		if (!(result instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK
			|| !(level.getBlockState(hit.getBlockPos()).getBlock() instanceof FoodBlock)) {
			return result;
		}
		Vec3 at = hit.getLocation();
		double lowest = hit.getBlockPos().getY() - 0.49;
		return at.y >= lowest ? result
			: new BlockHitResult(new Vec3(at.x, lowest, at.z), hit.getDirection(), hit.getBlockPos(), hit.isInside());
	}
}
