package alabaster.crabbersdelight.block;

import java.util.Map;

import alabaster.crabbersdelight.entity.LifePreserverSeat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Can be sat on when lying on the floor, and put on by sneaking. */
public class LifePreserverBlock extends Block implements SimpleWaterloggedBlock {
	public static final EnumProperty<AttachFace> FACE = BlockStateProperties.ATTACH_FACE;
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	private static final VoxelShape FLOOR = Shapes.join(Block.box(0, 0, 0, 16, 4, 16), Block.box(4, 0, 4, 12, 4, 12), BooleanOp.ONLY_FIRST);
	private static final Map<Direction, VoxelShape> WALL = ring(12);
	private static final Map<Direction, VoxelShape> CEILING = ring(6);

	public LifePreserverBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(FACE, AttachFace.FLOOR).setValue(FACING, Direction.NORTH)
				.setValue(WATERLOGGED, false));
	}

	/** An upright ring starting at the given depth of a block facing north. */
	private static Map<Direction, VoxelShape> ring(int z) {
		return Shapes.rotateHorizontal(Shapes.join(Block.box(0, 0, z, 16, 16, z + 4), Block.box(4, 4, z, 12, 12, z + 4),
				BooleanOp.ONLY_FIRST));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACE, FACING, WATERLOGGED);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = defaultBlockState().setValue(WATERLOGGED,
				context.getLevel().getFluidState(context.getClickedPos()).is(Fluids.WATER));
		return switch (context.getClickedFace()) {
			case UP -> state;
			case DOWN -> state.setValue(FACE, AttachFace.CEILING).setValue(FACING, context.getHorizontalDirection());
			default -> state.setValue(FACE, AttachFace.WALL).setValue(FACING, context.getClickedFace());
		};
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return switch (state.getValue(FACE)) {
			case WALL -> WALL.get(state.getValue(FACING));
			case CEILING -> CEILING.get(state.getValue(FACING));
			case FLOOR -> FLOOR;
		};
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	protected BlockState mirror(BlockState state, Mirror mirror) {
		return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
	}

	@Override
	protected FluidState getFluidState(BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
			Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
		if (state.getValue(WATERLOGGED)) {
			ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		}
		return state;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (player.isShiftKeyDown()) {
			return putOn(level, pos, player);
		}
		return state.getValue(FACE) == AttachFace.FLOOR ? sit(level, pos, player) : InteractionResult.PASS;
	}

	private InteractionResult putOn(Level level, BlockPos pos, Player player) {
		if (!player.getItemBySlot(EquipmentSlot.LEGS).isEmpty()) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			level.removeBlock(pos, false);
			player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(this));
			level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_GENERIC.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
		}
		return InteractionResult.SUCCESS;
	}

	private static InteractionResult sit(Level level, BlockPos pos, Player player) {
		if (player.isPassenger()) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		if (!level.getEntitiesOfClass(LifePreserverSeat.class, new AABB(pos)).isEmpty()) {
			return InteractionResult.PASS;
		}
		LifePreserverSeat seat = new LifePreserverSeat(level, pos);
		level.addFreshEntity(seat);
		player.startRiding(seat);
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
		super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
		for (LifePreserverSeat seat : level.getEntitiesOfClass(LifePreserverSeat.class, new AABB(pos))) {
			seat.ejectPassengers();
			seat.discard();
		}
	}
}
