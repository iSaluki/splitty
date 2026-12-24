package alabaster.crabbersdelight.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import alabaster.crabbersdelight.block.CrabTrapBlock;
import alabaster.crabbersdelight.block.CrabTrapBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Shows the catch inside the trap. */
class CrabTrapRenderer implements BlockEntityRenderer<CrabTrapBlockEntity, CrabTrapRenderer.State> {
	private static final int COLUMNS = 3;
	private static final double SPACING = 0.22;
	private static final double STAGGER = 0.06;

	static class State extends BlockEntityRenderState {
		final List<ItemStackRenderState> items = new ArrayList<>();
		float yRot;
	}

	private final ItemModelResolver itemModels;

	CrabTrapRenderer(BlockEntityRendererProvider.Context context) {
		itemModels = context.itemModelResolver();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(CrabTrapBlockEntity trap, State state, float partialTick, Vec3 camera,
			ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(trap, state, partialTick, camera, breakProgress);
		state.yRot = trap.getBlockState().getValue(CrabTrapBlock.FACING).toYRot();
		state.items.clear();
		for (int slot = 1; slot < trap.getContainerSize(); slot++) {
			ItemStackRenderState item = new ItemStackRenderState();
			itemModels.updateForTopItem(item, trap.getItem(slot), ItemDisplayContext.FIXED, trap.getLevel(), null, slot);
			state.items.add(item);
		}
	}

	@Override
	public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
		for (int index = 0; index < state.items.size(); index++) {
			ItemStackRenderState item = state.items.get(index);
			if (item.isEmpty()) {
				continue;
			}
			pose.pushPose();
			pose.translate(0.5, 0.3, 0.5);
			pose.rotateDegrees(Axis.YP, state.yRot);
			pose.translate((index % COLUMNS - 1) * SPACING, 0.0, (index / COLUMNS - 1) * SPACING + stagger(index + 1));
			pose.scale(0.4F, 0.4F, 0.4F);
			item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			pose.popPose();
		}
	}

	private static double stagger(int slot) {
		Random random = new Random(slot);
		return (random.nextBoolean() ? STAGGER : -STAGGER) * (0.4 + random.nextDouble() * 0.6);
	}
}
