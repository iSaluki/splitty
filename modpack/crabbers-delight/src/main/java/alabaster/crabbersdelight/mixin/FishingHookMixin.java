package alabaster.crabbersdelight.mixin;

import java.util.List;

import alabaster.crabbersdelight.fishing.FishingEvents;
import alabaster.crabbersdelight.fishing.HookState;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FishingHook.class)
abstract class FishingHookMixin implements HookState {
	@Unique
	private boolean crabbersdelight$inSpot;
	@Unique
	private boolean crabbersdelight$biting;

	@Inject(method = "<init>(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/Level;II)V", at = @At("RETURN"))
	private void crabbersdelight$cast(Player player, Level level, int luck, int lureSpeed, CallbackInfo info) {
		if (!level.isClientSide()) {
			FishingEvents.onCast((FishingHook) (Object) this, player);
		}
	}

	@ModifyVariable(method = "retrieve", at = @At("STORE"))
	private List<ItemStack> crabbersdelight$catch(List<ItemStack> items) {
		FishingHook hook = (FishingHook) (Object) this;
		Player owner = hook.getPlayerOwner();
		return owner == null ? items : FishingEvents.onCatch(hook, owner, items);
	}

	@Override
	public void crabbersdelight$enterSpot(boolean inSpot) {
		FishingHook hook = (FishingHook) (Object) this;
		if (inSpot && !crabbersdelight$inSpot && hook.level() instanceof ServerLevel level) {
			level.sendParticles(ParticleTypes.WAX_OFF, hook.getX(), hook.getY() + 0.5, hook.getZ(), 8, 0.3, 0.3, 0.3, 0.0);
		}
		crabbersdelight$inSpot = inSpot;
	}

	@Override
	public boolean crabbersdelight$startBite(boolean biting) {
		boolean started = biting && !crabbersdelight$biting;
		crabbersdelight$biting = biting;
		return started;
	}
}
