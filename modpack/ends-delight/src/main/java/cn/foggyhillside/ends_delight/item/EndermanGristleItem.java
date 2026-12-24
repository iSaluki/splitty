package cn.foggyhillside.ends_delight.item;

import cn.foggyhillside.ends_delight.EndsDelight;
import cn.foggyhillside.ends_delight.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import vectorwing.farmersdelight.common.item.ConsumableItem;
import vectorwing.farmersdelight.common.registry.ModDamageTypes;

/** Teleports the eater upwards, at the cost of some health. */
public class EndermanGristleItem extends ConsumableItem {
	private static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE,
			EndsDelight.id("enderman_gristle_teleport"));

	private final float damage;
	private final boolean onlySneaking;

	public EndermanGristleItem(Properties properties, float damage, boolean onlySneaking, boolean hasFoodEffectTooltip) {
		super(properties, hasFoodEffectTooltip);
		this.damage = damage;
		this.onlySneaking = onlySneaking;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity consumer) {
		ItemStack result = super.finishUsingItem(stack, level, consumer);
		if (level instanceof ServerLevel serverLevel && ModConfig.GRISTLE_TELEPORT.get()
				&& (!onlySneaking || consumer.isShiftKeyDown())) {
			for (int attempt = 0; attempt < 16; attempt++) {
				if (tryTeleport(serverLevel, consumer)) {
					break;
				}
			}
			if (consumer instanceof Player player) {
				player.resetCurrentImpulseContext();
				player.getCooldowns().addCooldown(new ItemStack(this), 20);
			}
		}
		return result;
	}

	private boolean tryTeleport(ServerLevel level, LivingEntity entity) {
		RandomSource random = entity.getRandom();
		int range = ModConfig.TELEPORT_RANGE_SIZE.get();
		int ceiling = level.getMinY() + level.getLogicalHeight() - 1;
		double x = entity.getX() + (random.nextDouble() - 0.5) * 8.0;
		double y = Mth.clamp(entity.getY() + random.nextInt(range) + ModConfig.TELEPORT_MAX_HEIGHT.get() + 1 - range,
				level.getMinY(), ceiling);
		double z = entity.getZ() + (random.nextDouble() - 0.5) * 8.0;
		Vec3 target = findGround(level, level.getWorldBorder().clampVec3ToBound(x, y, z),
				Math.max(entity.getY(), level.getMinY()), ceiling - 1);
		if (target == null) {
			return false;
		}
		AABB box = entity.getDimensions(entity.getPose()).makeBoundingBox(target);
		if (!level.noCollision(entity, box) || level.containsAnyLiquid(box)) {
			return false;
		}

		entity.stopRiding();
		Vec3 from = entity.position();
		entity.teleportTo(target.x, target.y, target.z);
		if (entity instanceof Player player && !player.isCreative()) {
			float share = entity.getHealth() < entity.getMaxHealth() * 0.3F ? 1.5F : damage;
			entity.hurtServer(level, ModDamageTypes.getSimpleDamageSource(level, DAMAGE), entity.getHealth() * share);
		}
		level.broadcastEntityEvent(entity, (byte) 46);
		if (entity instanceof PathfinderMob mob) {
			mob.getNavigation().stop();
		}
		level.gameEvent(GameEvent.TELEPORT, from, GameEvent.Context.of(entity));
		level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.CHORUS_FRUIT_TELEPORT,
				entity instanceof Player ? SoundSource.PLAYERS : SoundSource.NEUTRAL);
		entity.resetFallDistance();
		return true;
	}

	/** The first floor below {@code from}, but no lower than {@code minY}, so it never leads down. */
	private static Vec3 findGround(Level level, Vec3 from, double minY, double maxY) {
		if (!level.hasChunkAt(BlockPos.containing(from))) {
			return null;
		}
		double y = from.y;
		BlockPos pos = BlockPos.containing(from);
		while (pos.getY() > minY) {
			pos = pos.below();
			if (level.getBlockState(pos).is(BlockTags.ENTITIES_CAN_TELEPORT_TO) && y < maxY) {
				return new Vec3(from.x, y, from.z);
			}
			y--;
		}
		return null;
	}
}
