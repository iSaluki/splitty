package alabaster.crabbersdelight.fishing;

import java.util.ArrayList;
import java.util.List;

import alabaster.crabbersdelight.ModComponents;
import alabaster.crabbersdelight.ModItems;
import alabaster.crabbersdelight.block.TackleBoxBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** The tackle box a player fishes with: held, in the hotbar, or standing nearby. */
interface TackleBoxAccess {
	int RADIUS = 3;

	/** Not to be changed, use {@link #set}. */
	ItemStack get(int slot);

	void set(int slot, ItemStack stack);

	static @Nullable TackleBoxAccess find(Player player) {
		if (player.getMainHandItem().is(ModItems.TACKLE_BOX)) {
			return new Held(player.getMainHandItem());
		}
		if (player.getOffhandItem().is(ModItems.TACKLE_BOX)) {
			return new Held(player.getOffhandItem());
		}
		for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
			ItemStack stack = player.getInventory().getItem(slot);
			if (stack.is(ModItems.TACKLE_BOX)) {
				return new Held(stack);
			}
		}
		// Looking at blocks costs more, and only matters while fishing.
		return player.fishing == null ? null : findPlaced(player);
	}

	private static @Nullable TackleBoxAccess findPlaced(Player player) {
		BlockPos center = player.blockPosition();
		TackleBoxBlockEntity closest = null;
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-RADIUS, -RADIUS, -RADIUS), center.offset(RADIUS, RADIUS, RADIUS))) {
			if (player.level().getBlockEntity(pos) instanceof TackleBoxBlockEntity box
					&& (closest == null || pos.distSqr(center) < closest.getBlockPos().distSqr(center))) {
				closest = box;
			}
		}
		return closest == null ? null : new Placed(closest);
	}

	record Held(ItemStack box) implements TackleBoxAccess {
		@Override
		public ItemStack get(int slot) {
			ModComponents.Contents contents = box.get(ModComponents.TACKLE_BOX_CONTENTS);
			return contents == null ? ItemStack.EMPTY : contents.get(slot);
		}

		@Override
		public void set(int slot, ItemStack stack) {
			ModComponents.Contents contents = box.get(ModComponents.TACKLE_BOX_CONTENTS);
			if (contents != null && slot < contents.items().size()) {
				List<ItemStack> items = new ArrayList<>(contents.items());
				items.set(slot, stack);
				box.set(ModComponents.TACKLE_BOX_CONTENTS, new ModComponents.Contents(items));
			}
		}
	}

	record Placed(TackleBoxBlockEntity box) implements TackleBoxAccess {
		@Override
		public ItemStack get(int slot) {
			return box.getItem(slot);
		}

		@Override
		public void set(int slot, ItemStack stack) {
			box.setItem(slot, stack);
		}
	}
}
