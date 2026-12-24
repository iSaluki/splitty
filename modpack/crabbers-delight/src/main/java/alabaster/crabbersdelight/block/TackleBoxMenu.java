package alabaster.crabbersdelight.block;

import alabaster.crabbersdelight.CrabbersDelight;
import alabaster.crabbersdelight.ModMenus;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public class TackleBoxMenu extends StorageMenu {
	private static final Identifier LURE_ICON = CrabbersDelight.id("container/slot/lure");
	private static final Identifier LINE_ICON = CrabbersDelight.id("container/slot/line");
	private static final Identifier BAIT_ICON = CrabbersDelight.id("container/slot/bait");

	public TackleBoxMenu(int id, Inventory inventory) {
		this(id, inventory, new SimpleContainer(TackleBoxBlockEntity.SIZE));
	}

	TackleBoxMenu(int id, Inventory inventory, Container box) {
		super(ModMenus.TACKLE_BOX, id, box);
		addSlot(new BoxSlot(TackleBoxBlockEntity.LURE_SLOT, 19, 22, LURE_ICON));
		addSlot(new BoxSlot(TackleBoxBlockEntity.LINE_SLOT, 47, 22, LINE_ICON));
		addSlot(new BoxSlot(TackleBoxBlockEntity.BAIT_SLOT_1, 19, 50, BAIT_ICON));
		addSlot(new BoxSlot(TackleBoxBlockEntity.BAIT_SLOT_2, 47, 50, BAIT_ICON));
		for (int row = 0; row < 3; row++) {
			for (int column = 0; column < 5; column++) {
				addSlot(new BoxSlot(row * 5 + column, 80 + column * 18, 18 + row * 18, null));
			}
		}
		addStandardInventorySlots(inventory, 8, 84);
	}

	private final class BoxSlot extends Slot {
		private final @Nullable Identifier icon;

		private BoxSlot(int slot, int x, int y, @Nullable Identifier icon) {
			super(storage, slot, x, y);
			this.icon = icon;
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return TackleBoxBlockEntity.accepts(getContainerSlot(), stack);
		}

		@Override
		public @Nullable Identifier getNoItemIcon() {
			return icon;
		}
	}
}
