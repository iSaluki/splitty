package io.github.isaluki.splitty.packcompat.mixin;

import com.github.cargocats.init.DisplayDelightBlocks;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The shape depends on the block below, so the game mustn't cache it. */
@Mixin(DisplayDelightBlocks.class)
abstract class PlatePropertiesMixin {
	@ModifyReturnValue(method = "baseBlockSettings", at = @At("RETURN"))
	private static BlockBehaviour.Properties splittyPackCompat$dynamicShape(BlockBehaviour.Properties properties) {
		return properties.dynamicShape();
	}
}
