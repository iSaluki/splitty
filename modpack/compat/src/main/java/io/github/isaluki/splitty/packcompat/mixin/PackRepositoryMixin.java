package io.github.isaluki.splitty.packcompat.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.isaluki.splitty.packcompat.PackCompat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Keeps this mod's override packs on top, in new and existing worlds. Otherwise "delightful:overrides"
 * can land above them, depending on the order the world saved.
 */
@Mixin(PackRepository.class)
abstract class PackRepositoryMixin {
	@ModifyReturnValue(method = "rebuildSelected", at = @At("RETURN"))
	private List<Pack> splittyPackCompat$overridesOnTop(List<Pack> selected) {
		List<Pack> sorted = new ArrayList<>(selected);
		// Stable sort: everything else keeps its order.
		sorted.sort(Comparator.comparing(pack -> pack.getId().startsWith(PackCompat.MOD_ID + ":")));
		return List.copyOf(sorted);
	}
}
