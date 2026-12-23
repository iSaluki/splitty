package io.github.isaluki.splitty.packcompat.mixin;

import java.util.List;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.resources.SplashManager;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Shows only these title screen splashes. A splashes.txt isn't enough: the holiday and
 * "NAME IS YOU!" splashes are hard-coded.
 */
@Mixin(SplashManager.class)
abstract class SplashManagerMixin {
	@Unique
	private static final List<String> SPLASHES = List.of(
		"Hello Martyna!",
		"we love evie",
		"czachowskacraft",
		"brantcraft",
		"new aldi leaflet <3");

	@Shadow
	@Final
	private static RandomSource RANDOM;

	@Shadow
	private static Component literalSplash(String text) {
		throw new AssertionError();
	}

	@Inject(method = "getSplash", at = @At("HEAD"), cancellable = true)
	private void splittyPackCompat$packSplash(CallbackInfoReturnable<SplashRenderer> cir) {
		cir.setReturnValue(new SplashRenderer(literalSplash(SPLASHES.get(RANDOM.nextInt(SPLASHES.size())))));
	}
}
