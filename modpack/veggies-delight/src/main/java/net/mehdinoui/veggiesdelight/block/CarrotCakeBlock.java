package net.mehdinoui.veggiesdelight.block;

import net.mehdinoui.veggiesdelight.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import vectorwing.farmersdelight.common.tag.ModTags;
import vectorwing.farmersdelight.common.utility.ItemUtils;

/** A cake that feeds like its slices, and is sliced by using a knife on it. */
public class CarrotCakeBlock extends CakeBlock {
	public CarrotCakeBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
			InteractionHand hand, BlockHitResult hit) {
		if (!stack.is(ModTags.Items.KNIVES)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		removeSlice(level, pos, state, player);
		ItemUtils.spawnItemEntity(level, new ItemStack(ModItems.CARROT_CAKE_SLICE),
				pos.getX() + 0.45, pos.getY() + 0.3, pos.getZ() + 0.5, -0.05, 0.02, 0.0);
		level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 0.8F, 0.8F);
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!player.canEat(false)) {
			return level.isClientSide() && player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty()
					? InteractionResult.CONSUME : InteractionResult.PASS;
		}
		FoodProperties slice = ModItems.CARROT_CAKE_SLICE.components().get(DataComponents.FOOD);
		if (slice != null) {
			player.getFoodData().eat(slice);
		}
		removeSlice(level, pos, state, player);
		return InteractionResult.SUCCESS;
	}

	private static void removeSlice(Level level, BlockPos pos, BlockState state, Player player) {
		int bites = state.getValue(BITES);
		if (bites < MAX_BITES) {
			level.setBlock(pos, state.setValue(BITES, bites + 1), Block.UPDATE_ALL);
		} else {
			level.removeBlock(pos, false);
			level.gameEvent(player, GameEvent.BLOCK_DESTROY, pos);
		}
	}
}
