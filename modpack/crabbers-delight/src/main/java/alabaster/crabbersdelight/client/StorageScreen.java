package alabaster.crabbersdelight.client;

import alabaster.crabbersdelight.CrabbersDelight;
import alabaster.crabbersdelight.block.CrabTrapMenu;
import alabaster.crabbersdelight.block.TackleBoxBlockEntity;
import alabaster.crabbersdelight.block.TackleBoxMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

abstract class StorageScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
	private final Identifier texture;

	private StorageScreen(T menu, Inventory inventory, Component title, String texture, int height) {
		super(menu, inventory, title, 176, height);
		this.texture = CrabbersDelight.id("textures/gui/" + texture + ".png");
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		graphics.blit(RenderPipelines.GUI_TEXTURED, texture, leftPos, topPos, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);
	}

	static class CrabTrap extends StorageScreen<CrabTrapMenu> {
		CrabTrap(CrabTrapMenu menu, Inventory inventory, Component title) {
			super(menu, inventory, title, "crab_trap", 147);
			inventoryLabelY = 54;
		}
	}

	static class TackleBox extends StorageScreen<TackleBoxMenu> {
		TackleBox(TackleBoxMenu menu, Inventory inventory, Component title) {
			super(menu, inventory, title, "tackle_box", 177);
			inventoryLabelY = 74;
		}

		@Override
		protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
			super.extractTooltip(graphics, mouseX, mouseY);
			if (hoveredSlot == null || hoveredSlot.hasItem() || hoveredSlot.index >= TackleBoxBlockEntity.SIZE) {
				return;
			}
			String label = switch (hoveredSlot.getContainerSlot()) {
				case TackleBoxBlockEntity.LURE_SLOT -> "lure_slot";
				case TackleBoxBlockEntity.LINE_SLOT -> "line_slot";
				case TackleBoxBlockEntity.BAIT_SLOT_1, TackleBoxBlockEntity.BAIT_SLOT_2 -> "bait_slot";
				default -> null;
			};
			if (label != null) {
				graphics.setTooltipForNextFrame(font, Component.translatable("gui.crabbersdelight.tackle_box." + label), mouseX, mouseY);
			}
		}
	}
}
