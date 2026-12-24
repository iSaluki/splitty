package alabaster.crabbersdelight.client;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

import alabaster.crabbersdelight.CrabbersDelight;
import alabaster.crabbersdelight.fishing.FishingEvents;
import alabaster.crabbersdelight.item.LureItem;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.entity.state.FishingHookRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;

/** Shows the lure on a fishing hook. */
public final class LureHooks {
	private static final RenderStateDataKey<LureItem.Effect> LURE = RenderStateDataKey.create(() -> "crabbersdelight:lure");
	private static final Map<LureItem.Effect, RenderType> RENDER_TYPES = new EnumMap<>(LureItem.Effect.class);

	private LureHooks() {
	}

	public static void extract(FishingHook hook, FishingHookRenderState state) {
		Player owner = hook.getPlayerOwner();
		state.setData(LURE, owner == null ? null : FishingEvents.getLure(owner));
	}

	public static RenderType getRenderType(FishingHookRenderState state, RenderType original) {
		LureItem.Effect lure = state.getData(LURE);
		return lure == null ? original : RENDER_TYPES.computeIfAbsent(lure, effect -> RenderTypes.entityCutoutCull(
				CrabbersDelight.id("textures/entity/fishing_hook_" + effect.name().toLowerCase(Locale.ROOT) + ".png")));
	}
}
