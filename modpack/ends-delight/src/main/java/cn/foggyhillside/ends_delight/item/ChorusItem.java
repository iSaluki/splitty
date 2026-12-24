package cn.foggyhillside.ends_delight.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.consume_effects.TeleportRandomlyConsumeEffect;
import net.minecraft.world.level.Level;
import vectorwing.farmersdelight.common.item.ConsumableItem;

/** Teleports like chorus fruit, some only while sneaking. */
public class ChorusItem extends ConsumableItem {
	private final boolean onlySneaking;

	public ChorusItem(Properties properties, boolean hasFoodEffectTooltip, boolean hasCustomTooltip, boolean onlySneaking) {
		super(properties, hasFoodEffectTooltip, hasCustomTooltip);
		this.onlySneaking = onlySneaking;
	}

	@Override
	public void affectConsumer(ItemStack stack, Level level, LivingEntity consumer) {
		if (!onlySneaking || consumer.isShiftKeyDown()) {
			new TeleportRandomlyConsumeEffect().apply(level, stack, consumer);
			if (consumer instanceof Player player) {
				player.getCooldowns().addCooldown(stack, 20);
			}
		}
	}
}
