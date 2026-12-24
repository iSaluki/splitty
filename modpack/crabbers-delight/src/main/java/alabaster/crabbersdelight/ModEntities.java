package alabaster.crabbersdelight;

import alabaster.crabbersdelight.entity.Crab;
import alabaster.crabbersdelight.entity.FishingSpot;
import alabaster.crabbersdelight.entity.LifePreserverSeat;
import alabaster.crabbersdelight.entity.ThrownBottledNote;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;

public final class ModEntities {
	public static final EntityType<Crab> CRAB = register("crab", FabricEntityType.Builder.<Crab>createMob(Crab::new,
			MobCategory.CREATURE, mob -> mob.defaultAttributes(Crab::createAttributes).spawnPlacement(
					SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Crab::checkSpawnRules))
			.sized(0.7F, 0.7F));
	public static final EntityType<ThrownBottledNote> THROWN_BOTTLED_NOTE = register("thrown_bottled_note",
			EntityType.Builder.<ThrownBottledNote>of(ThrownBottledNote::new, MobCategory.MISC)
					.noLootTable().sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10));
	public static final EntityType<FishingSpot> FISHING_SPOT = register("fishing_spot",
			EntityType.Builder.<FishingSpot>of(FishingSpot::new, MobCategory.MISC)
					.noLootTable().sized(0.1F, 0.1F).noSave().clientTrackingRange(6).updateInterval(40));
	public static final EntityType<LifePreserverSeat> LIFE_PRESERVER_SEAT = register("life_preserver_seat",
			EntityType.Builder.<LifePreserverSeat>of(LifePreserverSeat::new, MobCategory.MISC)
					.noLootTable().sized(0.1F, 0.1F).noSave().clientTrackingRange(6).updateInterval(40));

	private ModEntities() {
	}

	static void init() {
	}

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		Identifier id = CrabbersDelight.id(name);
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, id, builder.build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
	}
}
