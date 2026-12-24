package io.github.isaluki.splitty.packcompat.mixin;

import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "snownee.lychee.util.RecipeResourceManager", remap = false)
public interface LycheeResourceManagerAccessor {
	@Accessor("delegate")
	ResourceManager splittyPackCompat$getDelegate();
}
