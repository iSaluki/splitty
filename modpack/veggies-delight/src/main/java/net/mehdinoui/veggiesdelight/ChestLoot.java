package net.mehdinoui.veggiesdelight;

import java.util.List;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;

/** Adds the mod's {@code chests/vd_*} tables to the vanilla chests they are named after. */
final class ChestLoot {
	private static final List<String> TABLES = List.of("abandoned_mineshaft", "pillager_outpost", "shipwreck_supply",
			"simple_dungeon", "village/village_desert_house", "village/village_plains_house",
			"village/village_savanna_house", "village/village_snowy_house", "village/village_taiga_house");

	private ChestLoot() {
	}

	static void init() {
		LootTableEvents.MODIFY.register((key, builder, source, registries) -> {
			if (!source.isBuiltin() || !key.identifier().getNamespace().equals("minecraft")) {
				return;
			}
			for (String table : TABLES) {
				if (key.identifier().getPath().equals("chests/" + table)) {
					Identifier added = VeggiesDelight.id("chests/vd_" + table.substring(table.indexOf('/') + 1));
					ResourceKey<LootTable> addedKey = ResourceKey.create(Registries.LOOT_TABLE, added);
					builder.withPool(LootPool.lootPool().add(NestedLootTable.lootTableReference(
							registries.lookupOrThrow(Registries.LOOT_TABLE).getOrThrow(addedKey))));
				}
			}
		});
	}
}
