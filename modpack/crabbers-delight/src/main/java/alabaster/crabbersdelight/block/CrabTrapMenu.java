package alabaster.crabbersdelight.block;

import alabaster.crabbersdelight.CrabbersDelight;
import alabaster.crabbersdelight.ModComponents;
import alabaster.crabbersdelight.ModMenus;
import alabaster.crabbersdelight.ModTags;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class CrabTrapMenu extends StorageMenu {
	private static final Identifier BAIT_ICON = CrabbersDelight.id("container/slot/bait");

	public CrabTrapMenu(int id, Inventory inventory) {
		this(id, inventory, new SimpleContainer(CrabTrapBlockEntity.SIZE));
	}

	CrabTrapMenu(int id, Inventory inventory, Container trap) {
		super(ModMenus.CRAB_TRAP, id, trap);
		addSlot(new Slot(trap, 0, 80, 13) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return stack.is(ModTags.CRAB_TRAP_BAIT);
			}

			@Override
			public Identifier getNoItemIcon() {
				return BAIT_ICON;
			}
		});
		for (int column = 0; column < 9; column++) {
			addSlot(new Slot(trap, column + 1, 8 + column * 18, 34) {
				@Override
				public int getMaxStackSize() {
					return CrabTrapBlockEntity.MAX_CATCH;
				}

				@Override
				public boolean mayPlace(ItemStack stack) {
					return ModComponents.canStore(stack);
				}
			});
		}
		addStandardInventorySlots(inventory, 8, 65);
	}
}
