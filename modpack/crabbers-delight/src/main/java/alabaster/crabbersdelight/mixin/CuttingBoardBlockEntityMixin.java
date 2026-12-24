package alabaster.crabbersdelight.mixin;

import alabaster.crabbersdelight.ModComponents;
import alabaster.crabbersdelight.fishing.FishSize;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;

@Mixin(CuttingBoardBlockEntity.class)
abstract class CuttingBoardBlockEntityMixin {
	@Shadow
	public abstract ItemStack getStoredItem();

	@Inject(method = "processStoredItemUsingTool", at = @At("HEAD"))
	private void crabbersdelight$rememberSize(ItemStack tool, Player player, CallbackInfoReturnable<Boolean> info) {
		FishSize.onCuttingBoard = getStoredItem().get(ModComponents.FISH_SIZE);
	}

	@Inject(method = "processStoredItemUsingTool", at = @At("RETURN"))
	private void crabbersdelight$forgetSize(ItemStack tool, Player player, CallbackInfoReturnable<Boolean> info) {
		FishSize.onCuttingBoard = null;
	}
}
