package alabaster.crabbersdelight.mixin;

import alabaster.crabbersdelight.client.LureHooks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.client.renderer.entity.state.FishingHookRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.entity.projectile.FishingHook;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FishingHookRenderer.class)
abstract class FishingHookRendererMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/projectile/FishingHook;Lnet/minecraft/client/renderer/entity/state/FishingHookRenderState;F)V",
			at = @At("TAIL"))
	private void crabbersdelight$findLure(FishingHook hook, FishingHookRenderState state, float partialTick, CallbackInfo info) {
		LureHooks.extract(hook, state);
	}

	@ModifyExpressionValue(method = "submit(Lnet/minecraft/client/renderer/entity/state/FishingHookRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
			at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
					target = "Lnet/minecraft/client/renderer/entity/FishingHookRenderer;RENDER_TYPE:Lnet/minecraft/client/renderer/rendertype/RenderType;"))
	private RenderType crabbersdelight$showLure(RenderType original, @Local(argsOnly = true) FishingHookRenderState state) {
		return LureHooks.getRenderType(state, original);
	}
}
