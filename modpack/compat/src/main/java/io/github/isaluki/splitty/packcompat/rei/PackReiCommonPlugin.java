package io.github.isaluki.splitty.packcompat.rei;

import io.github.isaluki.splitty.packcompat.PackCompat;
import me.shedaniel.rei.api.common.display.DisplaySerializerRegistry;
import me.shedaniel.rei.api.common.plugins.REICommonPlugin;
import me.shedaniel.rei.api.common.registry.display.ServerDisplayRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;

public final class PackReiCommonPlugin implements REICommonPlugin {
	@Override
	public void registerDisplaySerializer(DisplaySerializerRegistry registry) {
		registry.register(Identifier.fromNamespaceAndPath(PackCompat.MOD_ID, "station"), StationDisplay.SERIALIZER);
	}

	@Override
	public void registerDisplays(ServerDisplayRegistry registry) {
		MinecraftServer server = PackCompat.server();
		if (server != null) {
			new StationRecipes(server).displays().forEach(registry::add);
		}
	}
}
