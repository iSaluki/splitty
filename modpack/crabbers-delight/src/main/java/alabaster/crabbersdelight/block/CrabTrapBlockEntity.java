package alabaster.crabbersdelight.block;

import alabaster.crabbersdelight.CrabbersDelight;
import alabaster.crabbersdelight.ModBlockEntities;
import alabaster.crabbersdelight.ModComponents;
import alabaster.crabbersdelight.ModTags;
import alabaster.crabbersdelight.fishing.FishingEvents;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBiomeTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Slot 0 holds the bait, the others the catch. */
public class CrabTrapBlockEntity extends StorageBlockEntity implements MenuProvider {
	public static final int SIZE = 10;
	static final int MAX_CATCH = 8;
	private static final int MIN_TICKS = 4000;
	private static final int MAX_TICKS = 8000;

	private int tickCounter;

	public CrabTrapBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.CRAB_TRAP, pos, state, "handler", SIZE);
	}

	static void serverTick(Level level, BlockPos pos, BlockState state, CrabTrapBlockEntity trap) {
		RandomSource random = level.getRandom();
		if (trap.tickCounter < random.nextIntBetweenInclusive(MIN_TICKS, MAX_TICKS)) {
			trap.tickCounter += level.getBiome(pos).is(ConventionalBiomeTags.IS_AQUATIC) ? 2 : 1;
			return;
		}
		trap.tickCounter = 0;
		if (isSurroundedByWater(level, pos) && isUnderWater(level, pos)) {
			trap.catchSomething((ServerLevel) level);
		}
	}

	private void catchSomething(ServerLevel level) {
		ItemStack bait = items.getFirst();
		if (!bait.isEmpty() && !bait.is(ModTags.CRAB_TRAP_BAIT)) {
			return;
		}
		// An empty trap catches from the table of minecraft:air.
		ResourceKey<LootTable> table = ResourceKey.create(Registries.LOOT_TABLE, CrabbersDelight.id(
				"gameplay/crab_trap_loot/" + BuiltInRegistries.ITEM.getKey(bait.getItem()).getPath()));
		LootParams params = new LootParams.Builder(level)
				.withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(worldPosition))
				.withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
				.create(LootContextParamSets.FISHING);
		boolean caught = false;
		for (ItemStack stack : level.getServer().reloadableRegistries().getLootTable(table).getRandomItems(params)) {
			int count = stack.getCount();
			insert(stack);
			caught |= stack.getCount() != count;
			if (stack.isEmpty()) {
				items.set(0, FishingEvents.useUp(items.getFirst()));
			}
		}
		if (caught) {
			setChanged();
			level.playSound(null, worldPosition, SoundEvents.FISH_SWIM, SoundSource.BLOCKS, 0.5F, 1.0F);
		}
	}

	private void insert(ItemStack stack) {
		for (int slot = 1; slot < SIZE && !stack.isEmpty(); slot++) {
			ItemStack held = items.get(slot);
			int limit = Math.min(MAX_CATCH, stack.getMaxStackSize());
			if (held.isEmpty()) {
				items.set(slot, stack.split(limit));
			} else if (ItemStack.isSameItemSameComponents(held, stack) && held.getCount() < limit) {
				held.grow(stack.split(limit - held.getCount()).getCount());
			}
		}
	}

	private static boolean isUnderWater(LevelReader level, BlockPos pos) {
		if (!level.getFluidState(pos).is(FluidTags.WATER)) {
			return false;
		}
		for (Direction direction : Direction.values()) {
			if (level.getFluidState(pos.relative(direction)).is(FluidTags.WATER)) {
				return true;
			}
		}
		return false;
	}

	static boolean isSurroundedByWater(LevelReader level, BlockPos pos) {
		for (BlockPos nearby : BlockPos.betweenClosed(pos.offset(-1, 0, -1), pos.offset(1, 0, 1))) {
			if (!level.getFluidState(nearby).is(FluidTags.WATER)) {
				return false;
			}
		}
		return true;
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("tickCounter", tickCounter);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		tickCounter = input.getIntOr("tickCounter", 0);
	}

	@Override
	protected void applyImplicitComponents(DataComponentGetter components) {
		super.applyImplicitComponents(components);
		ModComponents.Contents contents = components.get(ModComponents.CRAB_TRAP_CONTENTS);
		if (contents != null) {
			setItems(contents.items());
		}
	}

	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder components) {
		super.collectImplicitComponents(components);
		if (!isEmpty()) {
			components.set(ModComponents.CRAB_TRAP_CONTENTS, new ModComponents.Contents(copyItems()));
		}
	}

	@Override
	public void removeComponentsFromTag(ValueOutput output) {
		output.discard("handler");
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return slot != 0 || stack.is(ModTags.CRAB_TRAP_BAIT);
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
		return slot == 0 && side == Direction.UP && canPlaceItem(slot, stack);
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
		return slot == 0 == (side == Direction.UP);
	}

	@Override
	public Component getDisplayName() {
		return Component.translatable("block.crabbersdelight.crab_trap");
	}

	@Override
	public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
		return new CrabTrapMenu(id, inventory, this);
	}
}
