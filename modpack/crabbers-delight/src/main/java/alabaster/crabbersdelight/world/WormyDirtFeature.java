package alabaster.crabbersdelight.world;

import alabaster.crabbersdelight.ModBlocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Replaces up to three neighbouring dirt blocks a little below the surface. */
public record WormyDirtFeature() implements Feature {
	public static final MapCodec<WormyDirtFeature> CODEC = MapCodec.unit(new WormyDirtFeature());
	private static final int DEPTH = 8;

	@Override
	public MapCodec<WormyDirtFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		BlockPos chosen = null;
		int seen = 0;
		for (int y = origin.getY(); y >= Math.max(level.getMinY(), origin.getY() - DEPTH); y--) {
			BlockPos pos = origin.atY(y);
			if (level.getBlockState(pos).is(Blocks.DIRT) && random.nextInt(++seen) == 0) {
				chosen = pos;
			}
		}
		if (chosen == null) {
			return false;
		}
		BlockPos.MutableBlockPos cursor = chosen.mutable();
		for (int i = 1 + random.nextInt(3); i > 0; i--) {
			if (level.getBlockState(cursor).is(Blocks.DIRT)) {
				level.setBlock(cursor, ModBlocks.WORMY_DIRT.defaultBlockState(), Block.UPDATE_CLIENTS);
			}
			cursor.move(Direction.Plane.HORIZONTAL.getRandomDirection(random));
		}
		return true;
	}
}
