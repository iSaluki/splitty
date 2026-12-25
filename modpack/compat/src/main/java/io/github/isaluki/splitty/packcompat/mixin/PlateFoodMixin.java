package io.github.isaluki.splitty.packcompat.mixin;

import com.github.cargocats.util.InteractionManager;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.isaluki.splitty.packcompat.plates.PlatePlacement;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** The same as {@link PlateItemMixin} for food placed by sneaking. */
@Mixin(InteractionManager.class)
abstract class PlateFoodMixin {
	@ModifyVariable(method = "tryPlaceItem", at = @At("HEAD"), argsOnly = true)
	private static BlockHitResult splittyPackCompat$onTop(BlockHitResult hit, @Local(argsOnly = true) ServerLevel level) {
		return PlatePlacement.redirect(level, hit);
	}
}
