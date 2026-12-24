package cn.foggyhillside.ends_delight.block;

import cn.foggyhillside.ends_delight.EndsDelight;
import cn.foggyhillside.ends_delight.block.entity.EndStoveBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import vectorwing.farmersdelight.common.block.StoveBlock;

/** Extends StoveBlock because Farmer's Delight only checks for a covered top on that class. */
public class EndStoveBlock extends StoveBlock {
	public EndStoveBlock(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new EndStoveBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide()) {
			return state.getValue(LIT) ? createTickerHelper(type, EndsDelight.END_STOVE, EndStoveBlockEntity::particleTick) : null;
		}
		return createStoveTicker(type, EndsDelight.END_STOVE);
	}
}
