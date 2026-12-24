package alabaster.crabbersdelight.mixin;

import alabaster.crabbersdelight.ModComponents;
import alabaster.crabbersdelight.fishing.FishSize;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SingleItemRecipe.class)
abstract class SingleItemRecipeMixin {
	/** Cooked fish keep their size. */
	@Inject(method = "assemble(Lnet/minecraft/world/item/crafting/SingleRecipeInput;)Lnet/minecraft/world/item/ItemStack;",
			at = @At("RETURN"))
	private void crabbersdelight$keepSize(SingleRecipeInput input, CallbackInfoReturnable<ItemStack> info) {
		FishSize size = input.item().get(ModComponents.FISH_SIZE);
		if (size != null && (Object) this instanceof AbstractCookingRecipe) {
			size.applyTo(info.getReturnValue());
		}
	}
}
