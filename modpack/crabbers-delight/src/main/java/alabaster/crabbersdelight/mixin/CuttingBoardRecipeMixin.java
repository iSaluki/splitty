package alabaster.crabbersdelight.mixin;

import java.util.List;

import alabaster.crabbersdelight.fishing.FishSize;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;

@Mixin(CuttingBoardRecipe.class)
abstract class CuttingBoardRecipeMixin {
	@Inject(method = "rollResults", at = @At("RETURN"))
	private void crabbersdelight$scaleBySize(RandomSource random, int fortune, CallbackInfoReturnable<List<ItemStack>> info) {
		if (FishSize.onCuttingBoard != null) {
			info.getReturnValue().forEach(FishSize.onCuttingBoard::scaleCount);
		}
	}
}
