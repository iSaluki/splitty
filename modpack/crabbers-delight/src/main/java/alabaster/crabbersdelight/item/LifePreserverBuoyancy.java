package alabaster.crabbersdelight.item;

import alabaster.crabbersdelight.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

/** Lifts whoever wears a life preserver until it is at the surface. */
public final class LifePreserverBuoyancy {
	private static final double WAIST_HEIGHT = 0.7;
	private static final int MAX_DEPTH = 8;

	private LifePreserverBuoyancy() {
	}

	public static void tick(LivingEntity entity) {
		if (!entity.isInWater() || !entity.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.LIFE_PRESERVER)) {
			return;
		}
		double depth = findSurface(entity) - entity.getY() - WAIST_HEIGHT;
		if (depth > 0.05) {
			Vec3 motion = entity.getDeltaMovement();
			entity.setDeltaMovement(motion.x, motion.y + Math.min(depth * 0.15, 0.08), motion.z);
		}
	}

	private static double findSurface(LivingEntity entity) {
		BlockPos.MutableBlockPos cursor = entity.blockPosition().mutable();
		double surface = cursor.getY();
		for (int i = 0; i < MAX_DEPTH; i++) {
			FluidState fluid = entity.level().getFluidState(cursor);
			if (!fluid.is(FluidTags.WATER)) {
				break;
			}
			surface = cursor.getY() + fluid.getHeight(entity.level(), cursor);
			cursor.move(0, 1, 0);
		}
		return surface;
	}
}
