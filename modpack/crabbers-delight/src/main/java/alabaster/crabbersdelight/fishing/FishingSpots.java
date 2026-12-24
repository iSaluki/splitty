package alabaster.crabbersdelight.fishing;

import alabaster.crabbersdelight.ModEntities;
import alabaster.crabbersdelight.entity.FishingSpot;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

/** Makes fishing spots appear near players, and scatters them when something swims or sails through. */
public final class FishingSpots {
	private static final int SPAWN_INTERVAL = 200;
	private static final int SEARCH_RADIUS = 32;
	private static final int CANDIDATES = 5;
	private static final int MAX_PER_AREA = 3;
	private static final int SHORE_CLEARANCE = 5;
	private static final int PLANT_RADIUS = 4;

	private FishingSpots() {
	}

	public static void init() {
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			if (level.getGameTime() % 20 != 0) {
				return;
			}
			for (Player player : level.players()) {
				level.getEntitiesOfClass(FishingSpot.class, new AABB(player.blockPosition()).inflate(48.0)).forEach(FishingSpots::check);
				if (level.getGameTime() % SPAWN_INTERVAL == 0 && !player.isSpectator()) {
					trySpawn(level, player);
				}
			}
		});
	}

	public static @Nullable FishingSpot find(Level level, BlockPos pos) {
		for (FishingSpot spot : level.getEntitiesOfClass(FishingSpot.class, new AABB(pos).inflate(8.0))) {
			if (spot.contains(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5)) {
				return spot;
			}
		}
		return null;
	}

	private static void check(FishingSpot spot) {
		int radius = spot.getRadius();
		AABB area = new AABB(spot.getX() - radius, spot.getY() - 2.0, spot.getZ() - radius,
				spot.getX() + radius + 1.0, spot.getY() + 2.0, spot.getZ() + radius + 1.0);
		if (!spot.level().getEntities(spot, area, FishingSpots::disturbs).isEmpty()) {
			spot.disturb();
		}
	}

	private static boolean disturbs(Entity entity) {
		return entity instanceof AbstractBoat || entity instanceof LivingEntity && !(entity instanceof AbstractFish)
				&& !entity.isSpectator() && entity.isInWater();
	}

	private static void trySpawn(ServerLevel level, Player player) {
		RandomSource random = level.getRandom();
		BlockPos best = null;
		int bestScore = 0;
		for (int i = 0; i < CANDIDATES; i++) {
			BlockPos surface = findSurface(level, player.getBlockX() + random.nextInt(SEARCH_RADIUS * 2) - SEARCH_RADIUS,
					player.getBlockZ() + random.nextInt(SEARCH_RADIUS * 2) - SEARCH_RADIUS);
			if (surface != null && find(level, surface) == null && isOpenWater(level, surface)) {
				int score = score(level, surface);
				if (score > bestScore) {
					bestScore = score;
					best = surface;
				}
			}
		}
		if (best == null) {
			return;
		}
		float chance = bestScore / 10.0F * (level.isRainingAt(best.above()) ? 1.75F : 1.0F);
		if (random.nextFloat() >= chance
				|| level.getEntitiesOfClass(FishingSpot.class, new AABB(best).inflate(64.0)).size() >= MAX_PER_AREA) {
			return;
		}
		FishingSpot spot = ModEntities.FISHING_SPOT.create(level, EntitySpawnReason.NATURAL);
		if (spot != null) {
			spot.snapTo(best.getX() + 0.5, best.getY() + 1.0, best.getZ() + 0.5, 0.0F, 0.0F);
			spot.setup(Math.min(2 + bestScore / 4, 5), 2400 + bestScore * 400);
			level.addFreshEntity(spot);
		}
	}

	private static @Nullable BlockPos findSurface(ServerLevel level, int x, int z) {
		BlockPos top = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, new BlockPos(x, 0, z)).below();
		return level.getFluidState(top).is(Fluids.WATER) ? top : null;
	}

	private static boolean isOpenWater(ServerLevel level, BlockPos center) {
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-SHORE_CLEARANCE, 0, -SHORE_CLEARANCE),
				center.offset(SHORE_CLEARANCE, 0, SHORE_CLEARANCE))) {
			if (pos.distSqr(center) <= SHORE_CLEARANCE * SHORE_CLEARANCE && !level.getFluidState(pos).is(Fluids.WATER)) {
				return false;
			}
		}
		return true;
	}

	/** Water plants and depth make a spot more likely, larger and longer-lived. */
	private static int score(ServerLevel level, BlockPos surface) {
		int score = 0;
		for (BlockPos pos : BlockPos.betweenClosed(surface.offset(-PLANT_RADIUS, 0, -PLANT_RADIUS),
				surface.offset(PLANT_RADIUS, 0, PLANT_RADIUS))) {
			Block block = level.getBlockState(pos).getBlock();
			if (block == Blocks.SEAGRASS || block == Blocks.TALL_SEAGRASS || block == Blocks.KELP || block == Blocks.KELP_PLANT) {
				score++;
			}
		}
		int depth = 0;
		while (depth < 4 && level.getFluidState(surface.below(depth)).is(Fluids.WATER)) {
			depth++;
		}
		return score + (depth >= 4 ? 3 : depth >= 2 ? 1 : 0);
	}
}
