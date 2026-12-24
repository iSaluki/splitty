package alabaster.crabbersdelight.fishing;

import java.util.ArrayList;
import java.util.List;

import alabaster.crabbersdelight.CrabbersDelight;
import alabaster.crabbersdelight.ModTags;
import alabaster.crabbersdelight.block.TackleBoxBlockEntity;
import alabaster.crabbersdelight.entity.FishingSpot;
import alabaster.crabbersdelight.item.CrabClawItem;
import alabaster.crabbersdelight.item.LureItem;
import alabaster.crabbersdelight.world.WorldEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jspecify.annotations.Nullable;

/** What lures, lines, bait and fishing spots do. */
public final class FishingEvents {
	private static final double LINE_SPEED = 1.5;
	private static final int BARBED_NIBBLE = 60;
	private static final double BARBED_DEPTH = 0.15;
	private static final int SPOT_MAX_WAIT = 60;

	private static final AttributeModifier MAGNETIC_LUCK = luck("magnetic_lure_luck", 2.0);
	private static final AttributeModifier STORM_LUCK = luck("storm_lure_luck", 3.0);
	private static final AttributeModifier THUNDER_LUCK = luck("storm_lure_luck", 6.0);
	private static final AttributeModifier SPOT_LUCK = luck("fishing_spot_luck", 6.0);
	private static final AttributeModifier OUTSIDE_LUCK = luck("outside_fishing_spot_luck_penalty", -4.0);

	private FishingEvents() {
	}

	private static AttributeModifier luck(String name, double amount) {
		return new AttributeModifier(CrabbersDelight.id(name), amount, AttributeModifier.Operation.ADD_VALUE);
	}

	public static void init() {
		ServerTickEvents.END_LEVEL_TICK.register(level -> List.copyOf(level.players()).forEach(player -> tick(level, player)));
	}

	public static LureItem.@Nullable Effect getLure(Player player) {
		TackleBoxAccess box = TackleBoxAccess.find(player);
		return box != null && box.get(TackleBoxBlockEntity.LURE_SLOT).getItem() instanceof LureItem lure ? lure.getEffect() : null;
	}

	private static void tick(ServerLevel level, ServerPlayer player) {
		LureItem.Effect lure = getLure(player);
		boolean storm = lure == LureItem.Effect.STORM && level.isRainingAt(player.blockPosition());
		CrabClawItem.setModifier(player, Attributes.LUCK, MAGNETIC_LUCK, lure == LureItem.Effect.MAGNETIC);
		CrabClawItem.setModifier(player, Attributes.LUCK, storm && level.isThundering() ? THUNDER_LUCK : STORM_LUCK, storm);

		FishingHook hook = player.fishing;
		FishingSpot spot = hook == null ? null : FishingSpots.find(level, hook.blockPosition());
		CrabClawItem.setModifier(player, Attributes.LUCK, SPOT_LUCK, spot != null);
		CrabClawItem.setModifier(player, Attributes.LUCK, OUTSIDE_LUCK, hook != null && spot == null);
		if (hook == null) {
			return;
		}
		HookState state = (HookState) hook;
		if (spot != null) {
			hook.timeUntilLured = Math.min(hook.timeUntilLured, SPOT_MAX_WAIT);
		}
		state.crabbersdelight$enterSpot(spot != null && hook.isInWater());

		boolean biting = hook.biting && hook.nibble > 0;
		if (lure == LureItem.Effect.BARBED) {
			if (state.crabbersdelight$startBite(biting)) {
				hook.nibble = Math.max(hook.nibble, BARBED_NIBBLE);
			}
			if (biting) {
				keepSubmerged(hook);
			}
		} else if (lure == LureItem.Effect.AUTOMATIC && biting) {
			retrieve(level, player, hook);
		}
	}

	private static void keepSubmerged(FishingHook hook) {
		BlockPos pos = hook.blockPosition();
		FluidState fluid = hook.level().getFluidState(pos);
		double target = pos.getY() + fluid.getHeight(hook.level(), pos) - BARBED_DEPTH;
		if (fluid.is(FluidTags.WATER) && hook.getY() > target) {
			hook.setPos(hook.getX(), target, hook.getZ());
			hook.setDeltaMovement(hook.getDeltaMovement().multiply(1.0, hook.getDeltaMovement().y > 0.0 ? 0.0 : 1.0, 1.0));
		}
	}

	private static void retrieve(ServerLevel level, ServerPlayer player, FishingHook hook) {
		for (InteractionHand hand : InteractionHand.values()) {
			ItemStack rod = player.getItemInHand(hand);
			if (rod.getItem() instanceof FishingRodItem) {
				rod.hurtAndBreak(hook.retrieve(rod), player, hand);
				level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FISHING_BOBBER_RETRIEVE,
						SoundSource.NEUTRAL, 1.0F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
				return;
			}
		}
	}

	/** Called when a player casts. */
	public static void onCast(FishingHook hook, Player player) {
		TackleBoxAccess box = TackleBoxAccess.find(player);
		if (box == null) {
			// The box may stand nearby, which find() skips before there is a hook.
			player.fishing = hook;
			box = TackleBoxAccess.find(player);
		}
		if (box != null && !box.get(TackleBoxBlockEntity.LINE_SLOT).isEmpty()) {
			hook.setDeltaMovement(hook.getDeltaMovement().scale(LINE_SPEED));
		}
	}

	/** Called with what a player has caught, before it is given out. */
	public static List<ItemStack> onCatch(FishingHook hook, Player owner, List<ItemStack> caught) {
		if (!(owner instanceof ServerPlayer player) || !(player.level() instanceof ServerLevel level)) {
			return caught;
		}
		List<ItemStack> items = new ArrayList<>(caught);
		TackleBoxAccess box = TackleBoxAccess.find(player);
		if (box != null) {
			List<ItemStack> baited = useBait(level, player, box);
			if (baited != null) {
				items = new ArrayList<>(baited);
			}
			if (baited != null || !box.get(TackleBoxBlockEntity.LURE_SLOT).isEmpty()) {
				WorldEvents.award(player, "main/master_baiter", "bait_catch");
			}
			if (!items.isEmpty()) {
				if (box.get(TackleBoxBlockEntity.LURE_SLOT).getItem() instanceof LureItem lure
						&& lure.getEffect() == LureItem.Effect.DOUBLE) {
					items.addAll(roll(level, player, hook, BuiltInLootTables.FISHING));
				}
				wear(level, player, box, TackleBoxBlockEntity.LURE_SLOT);
				wear(level, player, box, TackleBoxBlockEntity.LINE_SLOT);
			}
		}
		items.forEach(item -> FishSize.roll(player).applyTo(item));
		return items;
	}

	private static void wear(ServerLevel level, ServerPlayer player, TackleBoxAccess box, int slot) {
		ItemStack stack = box.get(slot).copy();
		if (!stack.isEmpty()) {
			stack.hurtAndBreak(1, level, player, item -> level.playSound(null, player.blockPosition(),
					SoundEvents.ITEM_BREAK.value(), SoundSource.PLAYERS, 0.8F, 1.0F));
			box.set(slot, stack);
		}
	}

	/** Bait replaces the catch with one from its own loot table. */
	private static @Nullable List<ItemStack> useBait(ServerLevel level, ServerPlayer player, TackleBoxAccess box) {
		int slot = box.get(TackleBoxBlockEntity.BAIT_SLOT_1).isEmpty() ? TackleBoxBlockEntity.BAIT_SLOT_2
				: TackleBoxBlockEntity.BAIT_SLOT_1;
		ItemStack bait = box.get(slot).copy();
		if (bait.isEmpty()) {
			return null;
		}
		ResourceKey<LootTable> table = ResourceKey.create(Registries.LOOT_TABLE, CrabbersDelight.id(
				"gameplay/fishing_bait_loot/" + BuiltInRegistries.ITEM.getKey(bait.getItem()).getPath()));
		if (level.getServer().reloadableRegistries().getLootTable(table) == LootTable.EMPTY) {
			return null;
		}
		box.set(slot, useUp(bait));
		return roll(level, player, player, table);
	}

	/** A bucket of chum lasts for many uses, any other bait for one. */
	public static ItemStack useUp(ItemStack bait) {
		if (!bait.is(ModTags.CHUMS)) {
			bait.shrink(1);
			return bait;
		}
		bait.setDamageValue(bait.getDamageValue() + 1);
		return bait.getDamageValue() >= bait.getMaxDamage() ? new ItemStack(Items.BUCKET) : bait;
	}

	private static List<ItemStack> roll(ServerLevel level, Player player, Entity fisher,
			ResourceKey<LootTable> table) {
		return level.getServer().reloadableRegistries().getLootTable(table).getRandomItems(new LootParams.Builder(level)
				.withParameter(LootContextParams.ORIGIN, fisher.position())
				.withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
				.withParameter(LootContextParams.THIS_ENTITY, fisher)
				.withLuck(player.getLuck())
				.create(LootContextParamSets.FISHING));
	}
}
