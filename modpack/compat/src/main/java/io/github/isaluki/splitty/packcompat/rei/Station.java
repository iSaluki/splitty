package io.github.isaluki.splitty.packcompat.rei;

import io.github.isaluki.splitty.packcompat.PackCompat;
import java.util.List;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import net.minecraft.network.chat.Component;

/** A crafting block whose mod only ships a JEI plugin. */
record Station(String recipeType, String name, List<String> blocks) {
	static final List<Station> ALL = List.of(
		new Station("brewinandchewin:fermenting", "keg", List.of("brewinandchewin:keg", "brewinandchewin:large_keg")),
		new Station("brewinandchewin:keg_pouring", "keg_pouring", List.of("brewinandchewin:keg", "brewinandchewin:large_keg")),
		new Station("hearthandharvest:aging", "cask", List.of("hearthandharvest:cask")),
		new Station("hearthandharvest:stomping", "stomping", List.of("hearthandharvest:stomping_basin")),
		new Station("culturaldelights:aging", "vat", List.of("culturaldelights:vat")),
		new Station("culturaldelights:baking", "oven", List.of("culturaldelights:oven")),
		new Station("ubesdelight:baking_mat", "baking_mat", List.of("ubesdelight:baking_mat_bamboo")));

	CategoryIdentifier<StationDisplay> category() {
		return CategoryIdentifier.of(PackCompat.MOD_ID, name);
	}

	Component title() {
		return Component.translatable("rei.splitty_pack_compat." + name);
	}

	static Station byName(String name) {
		return ALL.stream().filter(station -> station.name.equals(name)).findFirst().orElseThrow();
	}
}
