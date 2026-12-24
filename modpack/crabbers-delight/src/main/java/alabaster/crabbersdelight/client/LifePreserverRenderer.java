package alabaster.crabbersdelight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Wears the item around the waist. */
class LifePreserverRenderer implements ArmorRenderer {
	private static final float SCALE = 2.0F;
	private static final double WAIST = 0.575;

	@Override
	public void render(PoseStack pose, SubmitNodeCollector collector, ItemStack stack, HumanoidRenderState state, EquipmentSlot slot,
			int light, HumanoidModel<HumanoidRenderState> model) {
		if (slot != EquipmentSlot.LEGS) {
			return;
		}
		ItemStackRenderState item = new ItemStackRenderState();
		Minecraft minecraft = Minecraft.getInstance();
		minecraft.getItemModelResolver().updateForTopItem(item, stack, ItemDisplayContext.FIXED, minecraft.level, null, 0);
		pose.pushPose();
		pose.translate(0.0, WAIST, 0.0);
		pose.rotateDegrees(Axis.XP, 90.0F);
		pose.scale(SCALE, SCALE, SCALE);
		item.submit(pose, collector, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
		pose.popPose();
	}
}
