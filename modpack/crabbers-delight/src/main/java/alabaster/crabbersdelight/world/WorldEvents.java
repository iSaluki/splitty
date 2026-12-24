package alabaster.crabbersdelight.world;

import alabaster.crabbersdelight.CrabbersDelight;
import alabaster.crabbersdelight.ModItems;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;

public final class WorldEvents {
	/** What Fish of Thieves coconuts deal when they fall on someone. */
	private static final ResourceKey<DamageType> FALLING_COCONUT =
			ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath("fishofthieves", "coconut"));
	private static final double WORM_CHANCE = 0.01;

	private WorldEvents() {
	}

	public static void init() {
		addLoot(BuiltInLootTables.BURIED_TREASURE, "chests/cd_buried_treasure");
		addLoot(EntityTypes.FROG, "inject/frog");
		addLoot(EntityTypes.SQUID, "inject/squid");
		addLoot(EntityTypes.GLOW_SQUID, "inject/glow_squid");

		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (!player.hasInfiniteMaterials() && state.is(BlockTags.DIRT) && level.getRandom().nextDouble() < WORM_CHANCE) {
				Block.popResource(level, pos, new ItemStack(ModItems.WORM));
			}
		});
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, base, taken, blocked) -> {
			if (entity instanceof ServerPlayer player && source.is(FALLING_COCONUT)
					&& player.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
				wearCoconut(player);
			}
		});
	}

	private static void addLoot(EntityType<?> type, String table) {
		type.getDefaultLootTable().ifPresent(target -> addLoot(target, table));
	}

	private static void addLoot(ResourceKey<LootTable> target, String table) {
		ResourceKey<LootTable> added = ResourceKey.create(Registries.LOOT_TABLE, CrabbersDelight.id(table));
		LootTableEvents.MODIFY.register((key, builder, source, registries) -> {
			if (key.equals(target)) {
				builder.withPool(LootPool.lootPool().add(NestedLootTable.lootTableReference(
						registries.lookupOrThrow(Registries.LOOT_TABLE).getOrThrow(added))));
			}
		});
	}

	/** A coconut that falls on a bare head breaks and becomes a helmet. */
	private static void wearCoconut(ServerPlayer player) {
		player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 200, 0));
		player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 200, 2));
		player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.COCONUT_HELMET));
		player.level().playSound(null, player.blockPosition(), SoundEvents.GOAT_HORN_BREAK, SoundSource.PLAYERS, 1.0F, 1.0F);
	}

	/** For advancements that only code can grant. */
	public static void award(ServerPlayer player, String advancement, String criterion) {
		AdvancementHolder holder = player.level().getServer().getAdvancements().get(CrabbersDelight.id(advancement));
		if (holder != null) {
			player.getAdvancements().award(holder, criterion);
		}
	}
}
