package alabaster.crabbersdelight.block;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** An inventory saved the way NeoForge's ItemStackHandler does it, so that worlds can move between builds of the mod. */
abstract class StorageBlockEntity extends BlockEntity implements WorldlyContainer {
	private final String key;
	private final int[] slots;
	protected final NonNullList<ItemStack> items;

	StorageBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, String key, int size) {
		super(type, pos, state);
		this.key = key;
		items = NonNullList.withSize(size, ItemStack.EMPTY);
		slots = new int[size];
		for (int i = 0; i < size; i++) {
			slots[i] = i;
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ValueOutput inventory = output.child(key);
		inventory.putInt("Size", items.size());
		ContainerHelper.saveAllItems(inventory, items);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		items.clear();
		input.child(key).ifPresent(inventory -> ContainerHelper.loadAllItems(inventory, items));
	}

	/** The contents stay in the item. */
	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
	}

	static ItemStack toItem(Block block, @Nullable BlockEntity storage) {
		ItemStack stack = new ItemStack(block);
		if (storage != null) {
			stack.applyComponents(storage.collectComponents());
		}
		return stack;
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveCustomOnly(registries);
	}

	@Override
	public void setChanged() {
		super.setChanged();
		if (level != null && !level.isClientSide()) {
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
		}
	}

	protected void setItems(List<ItemStack> stacks) {
		for (int i = 0; i < items.size(); i++) {
			items.set(i, i < stacks.size() ? stacks.get(i).copy() : ItemStack.EMPTY);
		}
	}

	protected List<ItemStack> copyItems() {
		return items.stream().map(ItemStack::copy).toList();
	}

	@Override
	public int getContainerSize() {
		return items.size();
	}

	@Override
	public boolean isEmpty() {
		return items.stream().allMatch(ItemStack::isEmpty);
	}

	@Override
	public ItemStack getItem(int slot) {
		return items.get(slot);
	}

	@Override
	public ItemStack removeItem(int slot, int count) {
		ItemStack removed = ContainerHelper.removeItem(items, slot, count);
		if (!removed.isEmpty()) {
			setChanged();
		}
		return removed;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		return ContainerHelper.takeItem(items, slot);
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		items.set(slot, stack);
		setChanged();
	}

	@Override
	public boolean stillValid(Player player) {
		return Container.stillValidBlockEntity(this, player);
	}

	@Override
	public void clearContent() {
		items.clear();
		setChanged();
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		return slots;
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
		return canPlaceItem(slot, stack);
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
		return true;
	}
}
