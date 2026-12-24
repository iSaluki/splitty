package alabaster.crabbersdelight;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.Potion;

/** Brewed from an awkward potion and an ink sac. */
public final class ModPotions {
	public static final Holder<Potion> INKY_POTION = Registry.registerForHolder(BuiltInRegistries.POTION,
			CrabbersDelight.id("inky_potion"), new Potion("inky_potion", new MobEffectInstance(MobEffects.BLINDNESS, 300, 0)));

	private ModPotions() {
	}

	static void init() {
	}
}
