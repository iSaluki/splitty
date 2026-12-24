package alabaster.crabbersdelight.client;

import alabaster.crabbersdelight.CrabbersDelight;
import alabaster.crabbersdelight.entity.Crab;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.item.DyeColor;

class CrabRenderer extends MobRenderer<Crab, CrabRenderer.State, CrabModel> {
	static class State extends LivingEntityRenderState {
		final AnimationState idleAnimation = new AnimationState();
		DyeColor variant = DyeColor.RED;
	}

	CrabRenderer(EntityRendererProvider.Context context) {
		super(context, new CrabModel(context.bakeLayer(CrabModel.LAYER)), 0.3F);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(Crab crab, State state, float partialTick) {
		super.extractRenderState(crab, state, partialTick);
		state.idleAnimation.copyFrom(crab.idleAnimation);
		state.variant = crab.getVariant();
	}

	@Override
	public Identifier getTextureLocation(State state) {
		return CrabbersDelight.id("textures/entity/" + state.variant.getSerializedName() + "_crab.png");
	}

	/** Crabs walk sideways. */
	@Override
	protected void setupRotations(State state, PoseStack pose, float bodyRot, float scale) {
		super.setupRotations(state, pose, bodyRot, scale);
		pose.rotateDegrees(Axis.YP, -90.0F);
	}

	@Override
	protected void scale(State state, PoseStack pose) {
		if (state.isBaby) {
			pose.scale(0.5F, 0.5F, 0.5F);
		}
	}
}
