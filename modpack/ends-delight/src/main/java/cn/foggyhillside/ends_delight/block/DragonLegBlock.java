package cn.foggyhillside.ends_delight.block;

import java.util.Map;

import cn.foggyhillside.ends_delight.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import vectorwing.farmersdelight.common.utility.ShapeUtils;
import vectorwing.farmersdelight.common.utility.TextUtils;

/** A feast on two blocks, laid out like a bed: the head is placed first and the foot lies ahead of it. */
public class DragonLegBlock extends HorizontalDirectionalBlock {
	public static final IntegerProperty SERVINGS = IntegerProperty.create("servings", 0, 6);
	public static final EnumProperty<BedPart> PART = BlockStateProperties.BED_PART;

	private static final VoxelShape TRAY = Block.box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0);
	@SuppressWarnings("unchecked")
	private static final Map<Direction, VoxelShape>[] HEAD = new Map[] {
			shape(Block.box(6.0, 2.0, 0.0, 10.0, 6.0, 5.0)),
			shape(Block.box(2.0, 2.0, 0.0, 14.0, 5.0, 5.0), Block.box(6.0, 5.0, 0.0, 10.0, 15.0, 1.0)),
			shape(Block.box(2.0, 2.0, 0.0, 14.0, 8.0, 5.0), Block.box(6.0, 8.0, 0.0, 10.0, 15.0, 1.0)),
			shape(Block.box(2.0, 2.0, 0.0, 14.0, 13.0, 3.0)),
			shape(Block.box(2.0, 2.0, 0.0, 14.0, 13.0, 6.0)),
			shape(Block.box(2.0, 2.0, 0.0, 14.0, 13.0, 9.0)),
			shape(Block.box(2.0, 2.0, 0.0, 14.0, 13.0, 12.0))
	};
	@SuppressWarnings("unchecked")
	private static final Map<Direction, VoxelShape>[] FOOT = new Map[] {
			shape(Block.box(6.0, 2.0, 11.0, 10.0, 6.0, 16.0)),
			shape(Block.box(2.0, 2.0, 10.0, 14.0, 5.0, 16.0), Block.box(6.0, 5.0, 13.0, 10.0, 15.0, 16.0)),
			shape(Block.box(2.0, 2.0, 10.0, 14.0, 8.0, 16.0), Block.box(6.0, 8.0, 13.0, 10.0, 15.0, 16.0)),
			shape(Block.box(2.0, 2.0, 10.0, 14.0, 13.0, 16.0), Block.box(6.0, 5.0, 3.0, 10.0, 9.0, 10.0)),
			shape(Block.box(2.0, 2.0, 10.0, 14.0, 13.0, 16.0), Block.box(6.0, 5.0, 3.0, 10.0, 9.0, 10.0)),
			shape(Block.box(2.0, 2.0, 10.0, 14.0, 13.0, 16.0), Block.box(6.0, 5.0, 3.0, 10.0, 9.0, 10.0)),
			shape(Block.box(2.0, 2.0, 10.0, 14.0, 13.0, 16.0), Block.box(6.0, 5.0, 3.0, 10.0, 9.0, 10.0))
	};

	public DragonLegBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SERVINGS, 6)
				.setValue(PART, BedPart.HEAD));
	}

	private static Map<Direction, VoxelShape> shape(VoxelShape... meat) {
		return ShapeUtils.getShapesRotatedFromNorth(Shapes.or(TRAY, meat));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, SERVINGS, PART);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return (state.getValue(PART) == BedPart.HEAD ? HEAD : FOOT)[state.getValue(SERVINGS)].get(state.getValue(FACING));
	}

	private static Direction towardsOtherPart(BlockState state) {
		Direction facing = state.getValue(FACING);
		return state.getValue(PART) == BedPart.HEAD ? facing : facing.getOpposite();
	}

	private boolean isOtherPart(BlockState state, BlockState other) {
		return other.is(this) && other.getValue(PART) != state.getValue(PART);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
			Direction direction, BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
		if (direction == towardsOtherPart(state) && !isOtherPart(state, neighbour)) {
			return Blocks.AIR.defaultBlockState();
		}
		return super.updateShape(state, level, ticks, pos, direction, neighbourPos, neighbour, random);
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		// The head holds the drops, so in creative mode it has to go first.
		if (!level.isClientSide() && player.preventsBlockDrops() && state.getValue(PART) == BedPart.FOOT) {
			BlockPos headPos = pos.relative(towardsOtherPart(state));
			BlockState head = level.getBlockState(headPos);
			if (isOtherPart(state, head)) {
				level.setBlock(headPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
				level.levelEvent(player, 2001, headPos, Block.getId(head));
			}
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		Direction facing = context.getHorizontalDirection();
		BlockPos footPos = context.getClickedPos().relative(facing);
		Level level = context.getLevel();
		return level.getBlockState(footPos).canBeReplaced(context) && level.getWorldBorder().isWithinBounds(footPos)
				? defaultBlockState().setValue(FACING, facing) : null;
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		level.setBlockAndUpdate(pos.relative(state.getValue(FACING)), state.setValue(PART, BedPart.FOOT));
	}

	@Override
	protected InteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos, Player player,
			InteractionHand hand, BlockHitResult hit) {
		int servings = state.getValue(SERVINGS);
		if (servings == 0) {
			level.playSound(null, pos, SoundEvents.WOOD_BREAK, SoundSource.PLAYERS, 1.0F, 1.0F);
			level.destroyBlock(pos, true);
			return InteractionResult.SUCCESS;
		}
		if (!held.is(Items.BOWL)) {
			player.sendOverlayMessage(TextUtils.block("feast.use_container", new ItemStack(Items.BOWL).getHoverName()));
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (!level.isClientSide()) {
			BlockPos otherPos = pos.relative(towardsOtherPart(state));
			BlockState other = level.getBlockState(otherPos);
			if (isOtherPart(state, other)) {
				level.setBlock(otherPos, other.setValue(SERVINGS, servings - 1), Block.UPDATE_ALL);
			}
			level.setBlock(pos, state.setValue(SERVINGS, servings - 1), Block.UPDATE_ALL);
			held.consume(1, player);
			ItemStack serving = new ItemStack(ModItems.DRAGON_LEG_WITH_SAUCE);
			if (!player.getInventory().add(serving)) {
				player.drop(serving, false, Prediction.SERVER_ONLY);
			}
			level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_GENERIC.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
		}
		return InteractionResult.SUCCESS;
	}
}
