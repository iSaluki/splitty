package alabaster.crabbersdelight.entity;

import alabaster.crabbersdelight.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class LifePreserverSeat extends Entity {
	public LifePreserverSeat(EntityType<? extends LifePreserverSeat> type, Level level) {
		super(type, level);
		noPhysics = true;
		setNoGravity(true);
	}

	public LifePreserverSeat(Level level, BlockPos pos) {
		this(ModEntities.LIFE_PRESERVER_SEAT, level);
		setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
	}

	/** Only needed while someone sits on it. */
	@Override
	public void tick() {
		super.tick();
		if (!level().isClientSide() && tickCount > 1 && getPassengers().isEmpty()) {
			discard();
		}
	}

	@Override
	protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
		return new Vec3(0.0, 0.25, 0.0);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		return false;
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
	}
}
