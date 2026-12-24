package alabaster.crabbersdelight.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import vectorwing.farmersdelight.common.block.OrganicCompostBlock;
import vectorwing.farmersdelight.common.registry.ModBlocks;

/** Speeds up organic compost. */
public class WormItem extends Item {
	public WormItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		BlockState state = level.getBlockState(pos);
		if (!(state.getBlock() instanceof OrganicCompostBlock compost)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			int stage = state.getValue(OrganicCompostBlock.COMPOSTING);
			level.setBlockAndUpdate(pos, stage >= compost.getMaxCompostingStage() ? ModBlocks.RICH_SOIL.get().defaultBlockState()
					: state.setValue(OrganicCompostBlock.COMPOSTING, stage + 1));
			level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, pos, 0);
			context.getItemInHand().consume(1, context.getPlayer());
		}
		return InteractionResult.SUCCESS;
	}
}
