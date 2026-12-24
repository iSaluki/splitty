package cn.foggyhillside.ends_delight.block.entity;

import cn.foggyhillside.ends_delight.EndsDelight;
import cn.foggyhillside.ends_delight.block.EndStoveBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec2;
import vectorwing.farmersdelight.common.block.entity.AbstractStoveBlockEntity;

public class EndStoveBlockEntity extends AbstractStoveBlockEntity {
	private static final Vec2[] OFFSETS = {
			new Vec2(0.3F, 0.2F), new Vec2(0.0F, 0.2F), new Vec2(-0.3F, 0.2F),
			new Vec2(0.3F, -0.2F), new Vec2(0.0F, -0.2F), new Vec2(-0.3F, -0.2F)
	};

	public EndStoveBlockEntity(BlockPos pos, BlockState state) {
		super(EndsDelight.END_STOVE, pos, state, RecipeType.CAMPFIRE_COOKING);
	}

	@Override
	protected int getInventorySlotCount() {
		return OFFSETS.length;
	}

	@Override
	public Vec2 getStoveItemOffset(int index) {
		return OFFSETS[index];
	}

	public static void particleTick(Level level, BlockPos pos, BlockState state, EndStoveBlockEntity stove) {
		Direction front = state.getValue(EndStoveBlock.FACING);
		Direction side = front.getClockWise();
		for (int i = 0; i < OFFSETS.length; i++) {
			if (stove.getItems().getStackInSlot(i).isEmpty() || level.getRandom().nextFloat() >= 0.2F) {
				continue;
			}
			Vec2 offset = OFFSETS[i];
			if (front.getAxis() == Direction.Axis.X) {
				offset = new Vec2(offset.y, offset.x);
			}
			double x = pos.getX() + 0.5 - front.getStepX() * offset.x + side.getStepX() * offset.x;
			double z = pos.getZ() + 0.5 - front.getStepZ() * offset.y + side.getStepZ() * offset.y;
			for (int k = 0; k < 3; k++) {
				level.addParticle(ParticleTypes.SMOKE, x, pos.getY() + 1.0, z, 0.0, 5.0E-4, 0.0);
			}
		}
	}
}
