package cn.foggyhillside.ends_delight;

import java.util.Set;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;

/** Adds the mod's {@code entities/*} tables to the vanilla mobs they are named after. */
final class MobLoot {
	private static final Set<String> TABLES = Set.of("entities/ender_dragon", "entities/enderman",
			"entities/endermite", "entities/shulker");

	private MobLoot() {
	}

	static void init() {
		LootTableEvents.MODIFY.register((key, builder, source, registries) -> {
			String path = key.identifier().getPath();
			if (source.isBuiltin() && key.identifier().getNamespace().equals("minecraft") && TABLES.contains(path)) {
				ResourceKey<LootTable> added = ResourceKey.create(Registries.LOOT_TABLE, EndsDelight.id(path));
				builder.withPool(LootPool.lootPool().add(NestedLootTable.lootTableReference(
						registries.lookupOrThrow(Registries.LOOT_TABLE).getOrThrow(added))));
			}
		});
	}
}
