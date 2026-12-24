package alabaster.crabbersdelight.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Hints at the player's luck. */
public class ConchItem extends TooltipItem {
	private static final int COOLDOWN = 100;

	public ConchItem(Properties properties) {
		super(properties, "tooltip.crabbersdelight.conch.desc");
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!level.isClientSide()) {
			String key = "message.crabbersdelight.conch." + describe(player.getLuck()) + "." + (1 + player.getRandom().nextInt(3));
			player.sendOverlayMessage(Component.translatable(key).withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC));
			player.getCooldowns().addCooldown(player.getItemInHand(hand), COOLDOWN);
		}
		return InteractionResult.SUCCESS;
	}

	private static String describe(float luck) {
		if (luck <= -0.5F) {
			return "very_bad";
		} else if (luck < -0.05F) {
			return "bad";
		} else if (luck <= 0.05F) {
			return "neutral";
		}
		return luck < 0.5F ? "good" : "very_good";
	}
}
