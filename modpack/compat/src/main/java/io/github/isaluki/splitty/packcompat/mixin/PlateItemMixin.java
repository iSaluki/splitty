package io.github.isaluki.splitty.packcompat.mixin;

import com.github.cargocats.block.FoodBlock;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.isaluki.splitty.packcompat.plates.PlatePlacement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Lets plates go on fences and other thin blocks; see {@link PlatePlacement#redirect}. */
@Mixin(BlockItem.class)
abstract class PlateItemMixin {
	@Shadow
	@Final
	private Block block;

	@ModifyReturnValue(method = "updatePlacementContext", at = @At("RETURN"))
	private @Nullable BlockPlaceContext splittyPackCompat$onTop(@Nullable BlockPlaceContext context) {
		if (context == null || !(block instanceof FoodBlock) || context.replacingClickedOnBlock()) {
			return context;
		}
		Direction side = context.getClickedFace();
		BlockPos clicked = context.getClickedPos().relative(side.getOpposite());
		BlockHitResult hit = new BlockHitResult(context.getClickLocation(), side, clicked, context.isInside());
		BlockHitResult redirected = PlatePlacement.redirect(context.getLevel(), hit);
		return redirected == hit ? context : BlockPlaceContext.at(context, clicked.above(), Direction.UP);
	}
}
