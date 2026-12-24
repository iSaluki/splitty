package alabaster.crabbersdelight.item;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

/** An item with a line that says what it does. */
public class TooltipItem extends Item {
	private final String key;

	public TooltipItem(Properties properties, String key) {
		super(properties);
		this.key = key;
	}

	static Component line(String key, Object... args) {
		return Component.translatable(key, args).withStyle(ChatFormatting.GRAY);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip,
			TooltipFlag flag) {
		tooltip.accept(line(key));
	}

	public static class OfBlock extends BlockItem {
		private final String key;

		public OfBlock(Block block, Properties properties, String key) {
			super(block, properties);
			this.key = key;
		}

		@Override
		public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip,
				TooltipFlag flag) {
			tooltip.accept(line(key));
		}
	}
}
