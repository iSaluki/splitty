package alabaster.crabbersdelight;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

/** Tank-only fluids, used by casks and basins of other mods. They have no block or bucket. */
public final class ModFluids {
	public static final Fluid SEA_PICKLE_JUICE = register("sea_pickle_juice", true,
			() -> ModFluids.SEA_PICKLE_JUICE, () -> ModFluids.FLOWING_SEA_PICKLE_JUICE);
	public static final Fluid FLOWING_SEA_PICKLE_JUICE = register("flowing_sea_pickle_juice", false,
			() -> ModFluids.SEA_PICKLE_JUICE, () -> ModFluids.FLOWING_SEA_PICKLE_JUICE);
	public static final Fluid COCONUT_MILK = register("coconut_milk", true,
			() -> ModFluids.COCONUT_MILK, () -> ModFluids.FLOWING_COCONUT_MILK);
	public static final Fluid FLOWING_COCONUT_MILK = register("flowing_coconut_milk", false,
			() -> ModFluids.COCONUT_MILK, () -> ModFluids.FLOWING_COCONUT_MILK);

	private ModFluids() {
	}

	static void init() {
	}

	private static Fluid register(String name, boolean source, Supplier<Fluid> still, Supplier<Fluid> flowing) {
		return Registry.register(BuiltInRegistries.FLUID, CrabbersDelight.id(name), new TankFluid(source, still, flowing));
	}

	private static final class TankFluid extends FlowingFluid {
		private final boolean source;
		private final Supplier<Fluid> still;
		private final Supplier<Fluid> flowing;

		private TankFluid(boolean source, Supplier<Fluid> still, Supplier<Fluid> flowing) {
			this.source = source;
			this.still = still;
			this.flowing = flowing;
		}

		@Override
		protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
			super.createFluidStateDefinition(builder);
			builder.add(LEVEL);
		}

		@Override
		public Fluid getFlowing() {
			return flowing.get();
		}

		@Override
		public Fluid getSource() {
			return still.get();
		}

		@Override
		public boolean isSame(Fluid other) {
			return other == still.get() || other == flowing.get();
		}

		@Override
		public boolean isSource(FluidState state) {
			return source;
		}

		@Override
		public int getAmount(FluidState state) {
			return source ? 8 : state.getValue(LEVEL);
		}

		@Override
		protected boolean canConvertToSource(ServerLevel level) {
			return false;
		}

		@Override
		protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
			Block.dropResources(state, level, pos, state.hasBlockEntity() ? level.getBlockEntity(pos) : null);
		}

		@Override
		protected int getSlopeFindDistance(LevelReader level) {
			return 4;
		}

		@Override
		protected int getDropOff(LevelReader level) {
			return 1;
		}

		@Override
		public int getTickDelay(LevelReader level) {
			return 5;
		}

		@Override
		public Item getBucket() {
			return Items.AIR;
		}

		@Override
		protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, Fluid other, Direction direction) {
			return direction == Direction.DOWN && !isSame(other);
		}

		@Override
		protected float getExplosionResistance() {
			return 100.0F;
		}

		@Override
		protected BlockState createLegacyBlock(FluidState state) {
			return Blocks.AIR.defaultBlockState();
		}
	}
}
