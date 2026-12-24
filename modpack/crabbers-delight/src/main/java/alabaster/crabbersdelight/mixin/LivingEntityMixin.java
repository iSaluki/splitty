package alabaster.crabbersdelight.mixin;

import alabaster.crabbersdelight.item.LifePreserverBuoyancy;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
	@Inject(method = "tick", at = @At("TAIL"))
	private void crabbersdelight$float(CallbackInfo info) {
		LifePreserverBuoyancy.tick((LivingEntity) (Object) this);
	}
}
