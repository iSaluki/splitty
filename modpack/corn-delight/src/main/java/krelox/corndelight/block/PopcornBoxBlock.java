package krelox.corndelight.block;

import krelox.corndelight.item.CornDelightItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import vectorwing.farmersdelight.common.block.FeastBlock;

/** Popcorn is taken with a bare hand; the empty box turns back into paper. */
public class PopcornBoxBlock extends FeastBlock {
	public PopcornBoxBlock(Properties properties) {
		super(properties, () -> CornDelightItems.CARAMEL_POPCORN, true);
	}

	@Override
	protected InteractionResult takeServing(LevelAccessor level, BlockPos pos, BlockState state, Player player, InteractionHand hand) {
		int servings = state.getValue(SERVINGS);
		if (servings == 0) {
			level.playSound(null, pos, SoundEvents.WOOD_BREAK, SoundSource.PLAYERS, 0.8F, 0.8F);
			level.destroyBlock(pos, true);
			return InteractionResult.SUCCESS;
		}

		if (!player.getMainHandItem().isEmpty()) {
			player.sendOverlayMessage(Component.translatable("corndelight.block.popcorn.barehand"));
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}

		level.setBlock(pos, state.setValue(SERVINGS, servings - 1), 3);
		give(player, new ItemStack(CornDelightItems.CARAMEL_POPCORN));
		if (servings == 1) {
			give(player, new ItemStack(Items.PAPER));
			level.removeBlock(pos, false);
		}

		level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_GENERIC.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
		return InteractionResult.SUCCESS;
	}

	private static void give(Player player, ItemStack stack) {
		if (!player.getInventory().add(stack)) {
			player.drop(stack, false, Prediction.PREDICTED);
		}
	}
}
