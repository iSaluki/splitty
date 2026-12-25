package io.github.isaluki.splitty.packcompat.mixin;

import com.github.cargocats.block.DrinkFoodBlock;
import com.github.cargocats.block.FoodBlock;
import com.github.cargocats.block.PlatedFoodBlock;
import com.github.cargocats.block.SmallPlatedFoodBlock;
import com.github.cargocats.block.WideFoodBlock;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.isaluki.splitty.packcompat.plates.PlatePlacement;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Moves the hitbox of plates and food down with their model. */
@Mixin({FoodBlock.class, PlatedFoodBlock.class, SmallPlatedFoodBlock.class, WideFoodBlock.class, DrinkFoodBlock.class})
abstract class PlateShapeMixin {
	@ModifyReturnValue(method = "getShape", at = @At("RETURN"))
	private VoxelShape splittyPackCompat$rest(VoxelShape shape, BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		double drop = PlatePlacement.drop(level, pos);
		return drop > 0 ? shape.move(0, -drop, 0) : shape;
	}
}
