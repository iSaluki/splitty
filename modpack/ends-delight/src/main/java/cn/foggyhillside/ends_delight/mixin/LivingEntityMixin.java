package cn.foggyhillside.ends_delight.mixin;

import cn.foggyhillside.ends_delight.ModConfig;
import cn.foggyhillside.ends_delight.ModItems;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The Dragon Tooth Knife deals 3.5 times the damage to End mobs, after armour. */
@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
	@ModifyExpressionValue(method = "actuallyHurt", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/LivingEntity;getDamageAfterMagicAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"))
	private float endsDelight$hurtEndMobs(float damage, @Local(argsOnly = true) DamageSource source) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (source.getEntity() instanceof LivingEntity attacker
				&& attacker.getMainHandItem().is(ModItems.DRAGON_TOOTH_KNIFE)
				&& ModConfig.END_MOBS.get().contains(BuiltInRegistries.ENTITY_TYPE.getKey(self.getType()).toString())) {
			return damage * 3.5F;
		}
		return damage;
	}
}
