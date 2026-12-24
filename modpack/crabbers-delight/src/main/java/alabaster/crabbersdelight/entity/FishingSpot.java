package alabaster.crabbersdelight.entity;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** A shoal on the water surface where fishing is faster and luckier. */
public class FishingSpot extends Entity {
	public static final int FADE_TICKS = 20;
	private static final EntityDataAccessor<Integer> RADIUS = SynchedEntityData.defineId(FishingSpot.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> FADING = SynchedEntityData.defineId(FishingSpot.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> DISTURBED = SynchedEntityData.defineId(FishingSpot.class, EntityDataSerializers.BOOLEAN);

	private int age;
	private int lifetime = 2400;
	/** The client's tick at which the spot began to fade, or -1. */
	private int fadeStart = -1;

	public FishingSpot(EntityType<? extends FishingSpot> type, Level level) {
		super(type, level);
		noPhysics = true;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		data.define(RADIUS, 4);
		data.define(FADING, false);
		data.define(DISTURBED, false);
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
		super.onSyncedDataUpdated(accessor);
		if (FADING.equals(accessor) && isFading() && fadeStart < 0) {
			fadeStart = tickCount;
		}
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide()) {
			if (random.nextFloat() < 0.16F) {
				spawnParticles(ParticleTypes.BUBBLE_POP, 3 + random.nextInt(3));
			}
			if (random.nextFloat() < 0.05F) {
				spawnParticles(ParticleTypes.FISHING, 1 + random.nextInt(2));
			}
		} else if (++age >= lifetime) {
			discard();
		} else if (age >= lifetime - FADE_TICKS) {
			entityData.set(FADING, true);
		}
	}

	private void spawnParticles(ParticleOptions particle, int count) {
		for (int i = 0; i < count; i++) {
			double angle = random.nextDouble() * Math.PI * 2.0;
			double distance = Math.sqrt(random.nextDouble()) * getRadius();
			level().addParticle(particle, getX() + Math.cos(angle) * distance, getY() + 0.1,
					getZ() + Math.sin(angle) * distance, 0.0, 0.05, 0.0);
		}
	}

	public boolean contains(double x, double y, double z) {
		double dx = x - getX();
		double dz = z - getZ();
		return dx * dx + dz * dz <= getRadius() * getRadius() && Math.abs(y - getY()) <= 2.0;
	}

	public void setup(int radius, int lifetime) {
		entityData.set(RADIUS, radius);
		this.lifetime = lifetime;
	}

	public void disturb() {
		if (!isDisturbed()) {
			entityData.set(DISTURBED, true);
			lifetime = Math.min(lifetime, age + FADE_TICKS);
		}
	}

	public boolean isDisturbed() {
		return entityData.get(DISTURBED);
	}

	public int getRadius() {
		return entityData.get(RADIUS);
	}

	public boolean isFading() {
		return entityData.get(FADING);
	}

	/** Ticks since the spot began to fade, 0 before that. */
	public float getFadeTime(float partialTick) {
		return fadeStart < 0 ? 0.0F : Math.max(0.0F, tickCount + partialTick - fadeStart);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		return false;
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		age = input.getIntOr("Age", 0);
		setup(input.getIntOr("Radius", 4), input.getIntOr("LifetimeTicks", 2400));
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		output.putInt("Age", age);
		output.putInt("Radius", getRadius());
		output.putInt("LifetimeTicks", lifetime);
	}
}
