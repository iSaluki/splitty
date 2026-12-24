package alabaster.crabbersdelight.mixin;

import java.util.Map;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.fabricmc.fabric.impl.loot.LootUtil;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Lychee wraps the resource manager, so Fabric no longer finds the reload it belongs to and skips all loot events. */
@Mixin(value = LootUtil.class, remap = false)
abstract class LootUtilMixin {
	@Shadow
	@Final
	private static Map<ResourceManager, HolderLookup.Provider> RELOAD_PROVIDERS;

	@ModifyReturnValue(method = "getActiveReloadProvider", at = @At("RETURN"), require = 0)
	private static HolderLookup.@Nullable Provider findWrappedReload(HolderLookup.@Nullable Provider found) {
		synchronized (RELOAD_PROVIDERS) {
			return found == null && RELOAD_PROVIDERS.size() == 1 ? RELOAD_PROVIDERS.values().iterator().next() : found;
		}
	}
}
