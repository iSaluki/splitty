package alabaster.crabbersdelight.block;

import alabaster.crabbersdelight.ModBlockEntities;
import alabaster.crabbersdelight.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import org.jspecify.annotations.Nullable;

/** Turns compostable items into worms, one at a time. */
public class WormBinBlockEntity extends StorageBlockEntity {
	private static final int FUEL_SLOT = 0;
	private static final int WORM_SLOT = 1;
	private static final int DEGRADE_TIME = 1200;
	private static final int MAX_WORMS = 16;

	private int progress;

	public WormBinBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.WORM_BIN, pos, state, "Inventory", 2);
	}

	static void serverTick(Level level, BlockPos pos, BlockState state, WormBinBlockEntity bin) {
		ItemStack fuel = bin.items.get(FUEL_SLOT);
		if (fuel.isEmpty()) {
			bin.progress = 0;
			return;
		}
		ServerLevel server = (ServerLevel) level;
		if (++bin.progress >= DEGRADE_TIME) {
			bin.progress = 0;
			int worms = bin.items.get(WORM_SLOT).getCount() + wormsFor(fuel);
			bin.items.set(WORM_SLOT, new ItemStack(ModItems.WORM, Math.min(MAX_WORMS, worms)));
			fuel.shrink(1);
			bin.setChanged();
			server.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
					10, 0.25, 0.15, 0.25, 0.0);
		}
		if (level.getRandom().nextFloat() < 0.1F) {
			server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PODZOL.defaultBlockState()),
					pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 2, 0.2, 0.05, 0.2, 0.0);
		}
	}

	/** Two worms, or three for what a composter values most. */
	private static int wormsFor(ItemStack fuel) {
		Compostable compostable = fuel.get(DataComponents.COMPOSTABLE);
		return compostable != null && compostable.layers() instanceof ResolvableInt.Reference(var key)
				&& (key == ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH || key == ContextIntProviders.COMPOSTABLE_ALWAYS_ADD_ONE)
				? 3 : 2;
	}

	boolean insertFuel(ItemStack stack) {
		if (!canPlaceItem(FUEL_SLOT, stack) || !items.get(FUEL_SLOT).isEmpty()) {
			return false;
		}
		progress = 0;
		setItem(FUEL_SLOT, stack.split(1));
		return true;
	}

	ItemStack takeFuel() {
		progress = 0;
		return removeItem(FUEL_SLOT, 1);
	}

	ItemStack takeWorms() {
		return removeItem(WORM_SLOT, MAX_WORMS);
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return slot == FUEL_SLOT && stack.has(DataComponents.COMPOSTABLE);
	}

	@Override
	public int getMaxStackSize(ItemStack stack) {
		return stack.is(ModItems.WORM) && !stack.has(DataComponents.COMPOSTABLE) ? MAX_WORMS : 1;
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
		return side == Direction.UP && canPlaceItem(slot, stack) && items.get(FUEL_SLOT).isEmpty();
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
		return slot == WORM_SLOT && side != Direction.UP;
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("Progress", progress);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		progress = input.getIntOr("Progress", 0);
	}
}
