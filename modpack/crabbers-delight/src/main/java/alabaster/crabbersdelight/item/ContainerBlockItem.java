package alabaster.crabbersdelight.item;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

import alabaster.crabbersdelight.ModBlocks;
import alabaster.crabbersdelight.ModComponents;
import alabaster.crabbersdelight.block.TackleBoxBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

/** Lists what is inside. The game moves the contents between item and block. */
public abstract class ContainerBlockItem extends BlockItem {
	private ContainerBlockItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	public boolean canFitInsideContainerItems() {
		return false;
	}

	public static class CrabTrap extends ContainerBlockItem {
		public CrabTrap(Properties properties) {
			super(ModBlocks.CRAB_TRAP, properties);
		}

		@Override
		public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip,
				TooltipFlag flag) {
			ModComponents.Contents contents = stack.get(ModComponents.CRAB_TRAP_CONTENTS);
			if (contents == null) {
				return;
			}
			if (!contents.get(0).isEmpty()) {
				tooltip.accept(TooltipItem.line("item.crabbersdelight.crab_trap.bait", contents.get(0).getHoverName()));
			}
			contents.items().stream().skip(1).filter(item -> !item.isEmpty()).forEach(item -> tooltip.accept(
					Component.literal(item.getCount() + "x ").append(item.getHoverName()).withStyle(ChatFormatting.GRAY)));
		}
	}

	public static class TackleBox extends ContainerBlockItem {
		public TackleBox(Properties properties) {
			super(ModBlocks.TACKLE_BOX, properties);
		}

		@Override
		public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip,
				TooltipFlag flag) {
			ModComponents.Contents contents = stack.get(ModComponents.TACKLE_BOX_CONTENTS);
			if (contents == null) {
				return;
			}
			ItemStack lure = contents.get(TackleBoxBlockEntity.LURE_SLOT);
			if (!lure.isEmpty()) {
				tooltip.accept(TooltipItem.line("item.crabbersdelight.tackle_box.lure", lure.getHoverName()));
			}
			ItemStack line = contents.get(TackleBoxBlockEntity.LINE_SLOT);
			if (!line.isEmpty()) {
				tooltip.accept(TooltipItem.line("item.crabbersdelight.tackle_box.line", line.getHoverName()));
			}
			List<String> baits = Stream.of(TackleBoxBlockEntity.BAIT_SLOT_1, TackleBoxBlockEntity.BAIT_SLOT_2)
					.map(contents::get).filter(bait -> !bait.isEmpty()).map(bait -> bait.getHoverName().getString()).toList();
			if (!baits.isEmpty()) {
				tooltip.accept(TooltipItem.line("item.crabbersdelight.tackle_box.bait", String.join(", ", baits)));
			}
		}
	}
}
