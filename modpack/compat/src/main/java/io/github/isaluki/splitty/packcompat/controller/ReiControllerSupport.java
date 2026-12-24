package io.github.isaluki.splitty.packcompat.controller;

import dev.isxander.controlify.api.ControlifyEntrypoint;
import net.fabricmc.loader.api.FabricLoader;

/** Makes Roughly Enough Items usable with player 2's controller. Only Controlify loads this class. */
public final class ReiControllerSupport implements ControlifyEntrypoint {
	@Override
	public void onControlifyInitialize() {
		if (FabricLoader.getInstance().isModLoaded("roughlyenoughitems")) {
			ReiActions.register();
			ReiBehaviour.register();
			ReiGuide.register();
		}
	}
}
