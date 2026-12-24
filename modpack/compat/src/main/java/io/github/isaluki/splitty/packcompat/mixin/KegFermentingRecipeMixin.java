package io.github.isaluki.splitty.packcompat.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.Optional;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import umpaz.brewinandchewin.common.crafting.FluidIngredientWithAmount;
import umpaz.brewinandchewin.common.crafting.KegFermentingRecipe;
import umpaz.brewinandchewin.common.utility.KegRecipeWrapper;

/**
 * Brewin' and Chewin' doesn't compare the fluid when a recipe has a single ingredient, so only the first of
 * several such recipes (goat and cow cheese, each juice with sugar) could ever be made.
 */
@Pseudo
@Mixin(KegFermentingRecipe.class)
abstract class KegFermentingRecipeMixin {
	@Shadow
	public abstract Optional<FluidIngredientWithAmount> getFluidIngredient();

	@ModifyReturnValue(method = "matches(Lumpaz/brewinandchewin/common/utility/KegRecipeWrapper;Lnet/minecraft/world/level/Level;)Z",
		at = @At("RETURN"))
	private boolean splittyPackCompat$checkFluid(boolean matches, KegRecipeWrapper keg, Level level) {
		return matches && getFluidIngredient()
			.map(fluid -> !keg.getFluid().isEmpty() && fluid.ingredient().matches(keg.getFluid()))
			.orElseGet(() -> keg.getFluid().isEmpty());
	}
}
