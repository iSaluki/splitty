package alabaster.crabbersdelight.block;

import alabaster.crabbersdelight.ModBlockEntities;
import alabaster.crabbersdelight.ModComponents;
import alabaster.crabbersdelight.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueOutput;

public class TackleBoxBlockEntity extends StorageBlockEntity implements MenuProvider {
	public static final int LURE_SLOT = 15;
	public static final int LINE_SLOT = 16;
	public static final int BAIT_SLOT_1 = 17;
	public static final int BAIT_SLOT_2 = 18;
	public static final int SIZE = 19;

	public TackleBoxBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.TACKLE_BOX, pos, state, "handler", SIZE);
	}

	public static boolean accepts(int slot, ItemStack stack) {
		return ModComponents.canStore(stack) && switch (slot) {
			case LURE_SLOT -> stack.is(ModTags.FISHING_LURE);
			case LINE_SLOT -> stack.is(ModTags.FISHING_LINE);
			case BAIT_SLOT_1, BAIT_SLOT_2 -> stack.is(ModTags.FISHING_BAIT);
			default -> true;
		};
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return accepts(slot, stack);
	}

	@Override
	protected void applyImplicitComponents(DataComponentGetter components) {
		super.applyImplicitComponents(components);
		ModComponents.Contents contents = components.get(ModComponents.TACKLE_BOX_CONTENTS);
		if (contents != null) {
			setItems(contents.items());
		}
	}

	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder components) {
		super.collectImplicitComponents(components);
		if (!isEmpty()) {
			components.set(ModComponents.TACKLE_BOX_CONTENTS, new ModComponents.Contents(copyItems()));
		}
	}

	@Override
	public void removeComponentsFromTag(ValueOutput output) {
		output.discard("handler");
	}

	@Override
	public Component getDisplayName() {
		return Component.translatable("block.crabbersdelight.tackle_box");
	}

	@Override
	public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
		return new TackleBoxMenu(id, inventory, this);
	}
}
