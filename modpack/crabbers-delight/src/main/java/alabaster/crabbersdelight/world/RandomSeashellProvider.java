package alabaster.crabbersdelight.world;

import alabaster.crabbersdelight.ModBlocks;
import alabaster.crabbersdelight.block.SeashellBlock;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record RandomSeashellProvider(boolean waterlogged) implements BlockStateProvider {
	public static final MapCodec<RandomSeashellProvider> CODEC = Codec.BOOL.optionalFieldOf("waterlogged", false)
			.xmap(RandomSeashellProvider::new, RandomSeashellProvider::waterlogged);

	@Override
	public MapCodec<RandomSeashellProvider> codec() {
		return CODEC;
	}

	@Override
	public BlockState getState(LevelAccessor level, RandomSource random, BlockPos pos) {
		return ((SeashellBlock) ModBlocks.SEASHELLS).randomState(random).setValue(SeashellBlock.WATERLOGGED, waterlogged);
	}
}
