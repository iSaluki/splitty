package io.github.isaluki.splitty.packcompat.plates;

import com.github.cargocats.block.FoodBlock;
import java.util.function.Predicate;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperBlockStateModel;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** Draws plates and food resting on the block below, without the wooden frame Display Delight puts under them. */
public final class PlateClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// After Display Delight's own wrapper, which looks for the plate by its original position.
		ModelLoadingPlugin.register(plugin -> plugin.modifyBlockModelAfterBake().register(ModelModifier.WRAP_LAST_PHASE,
			(model, context) -> context.state().getBlock() instanceof FoodBlock ? new RestingModel(model) : model));
	}

	private static final class RestingModel extends WrapperBlockStateModel {
		RestingModel(BlockStateModel model) {
			super(model);
		}

		@Override
		public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state,
			RandomSource random, Predicate<@Nullable Direction> cullTest) {
			float drop = (float) PlatePlacement.drop(level, pos);
			emitter.pushTransform(quad -> {
				if (isFrame(quad)) {
					return false;
				}
				if (drop > 0) {
					for (int i = 0; i < 4; i++) {
						quad.pos(i, quad.x(i), quad.y(i) - drop, quad.z(i));
					}
				}
				return true;
			});
			super.emitQuads(emitter, level, pos, state, random, cullTest);
			emitter.popTransform();
		}

		@Override
		public @Nullable Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
			// Depends on the block below, so it can't be shared.
			return null;
		}

		/** The frame is everything that reaches into the block below, plus its full-width top. */
		private static boolean isFrame(MutableQuadView quad) {
			float minX = 1, maxX = 0, minY = 1, maxY = -1;
			for (int i = 0; i < 4; i++) {
				minX = Math.min(minX, quad.x(i));
				maxX = Math.max(maxX, quad.x(i));
				minY = Math.min(minY, quad.y(i));
				maxY = Math.max(maxY, quad.y(i));
			}
			return minY < -0.1F || maxY < 0.001F && minX < 0.001F && maxX > 0.999F;
		}
	}
}
