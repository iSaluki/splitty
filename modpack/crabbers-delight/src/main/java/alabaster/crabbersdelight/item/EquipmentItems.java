package alabaster.crabbersdelight.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Holder;
import org.jspecify.annotations.Nullable;

/** Equipment that gives effects while it is worn and wears out over time. */
public final class EquipmentItems {
	private static final int EFFECT_DURATION = 10;

	private EquipmentItems() {
	}

	private static void refresh(Player player, Holder<MobEffect> effect) {
		player.addEffect(new MobEffectInstance(effect, EFFECT_DURATION, 0, false, false, true));
	}

	public static class PearlNecklace extends Item {
		public PearlNecklace(Properties properties) {
			super(properties);
		}

		@Override
		public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
			if (slot == EquipmentSlot.CHEST && owner instanceof Player player && player.isInWaterOrRain()) {
				refresh(player, MobEffects.DOLPHINS_GRACE);
				refresh(player, MobEffects.WATER_BREATHING);
				if (level.getGameTime() % 100 == 0) {
					stack.hurtAndBreak(1, player, slot);
				}
			}
		}
	}

	public static class CoconutHelmet extends Item {
		public CoconutHelmet(Properties properties) {
			super(properties);
		}

		@Override
		public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
			if (slot == EquipmentSlot.HEAD && owner instanceof Player player) {
				refresh(player, MobEffects.RESISTANCE);
				if (level.getGameTime() % 600 == 0) {
					stack.hurtAndBreak(1, player, slot);
				}
			}
		}
	}
}
