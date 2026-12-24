package cn.foggyhillside.ends_delight.block;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.consume_effects.TeleportRandomlyConsumeEffect;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import vectorwing.farmersdelight.common.block.PieBlock;

public class ChorusFruitPieBlock extends PieBlock {
	public ChorusFruitPieBlock(Properties properties, Supplier<Item> slice) {
		super(properties, slice);
	}

	@Override
	protected InteractionResult consumeBite(Level level, BlockPos pos, BlockState state, Player player) {
		boolean teleport = !level.isClientSide() && player.isShiftKeyDown() && player.canEat(false);
		InteractionResult result = super.consumeBite(level, pos, state, player);
		if (teleport) {
			new TeleportRandomlyConsumeEffect().apply(level, getPieSliceItem(), player);
		}
		return result;
	}
}
