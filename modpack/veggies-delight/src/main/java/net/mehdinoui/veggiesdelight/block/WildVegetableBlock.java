package net.mehdinoui.veggiesdelight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockState;

public class WildVegetableBlock extends FlowerBlock {
	private final boolean growsOnSand;

	public WildVegetableBlock(Properties properties, boolean growsOnSand) {
		super(MobEffects.LUCK, 5.0F, properties);
		this.growsOnSand = growsOnSand;
	}

	@Override
	protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
		return super.mayPlaceOn(state, level, pos)
				|| growsOnSand && (state.is(Blocks.SAND) || state.is(Blocks.RED_SAND));
	}
}
