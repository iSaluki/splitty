package io.github.isaluki.splitty.packcompat.mixin;

import net.fabricmc.fabric.impl.loot.LootUtil;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Lychee wraps the resource manager, so Fabric API no longer recognises it and skips every loot table
 * change made by mods, such as straw from grass or ham from pigs.
 */
@Mixin(value = LootUtil.class, remap = false)
abstract class LootUtilMixin {
	@ModifyVariable(method = "getActiveReloadProvider", at = @At("HEAD"), argsOnly = true)
	private static ResourceManager splittyPackCompat$unwrapLychee(ResourceManager manager) {
		return manager instanceof LycheeResourceManagerAccessor lychee ? lychee.splittyPackCompat$getDelegate() : manager;
	}
}
