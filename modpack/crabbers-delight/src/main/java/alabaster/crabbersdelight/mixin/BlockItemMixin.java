package alabaster.crabbersdelight.mixin;

import alabaster.crabbersdelight.item.CrabClawItem;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
abstract class BlockItemMixin {
	@Inject(method = "place", at = @At("RETURN"))
	private void crabbersdelight$wearClaw(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> info) {
		Player player = context.getPlayer();
		if (player != null && !context.getLevel().isClientSide() && info.getReturnValue().consumesAction()) {
			CrabClawItem.wearFromBlock(player, context.getClickedPos());
		}
	}
}
