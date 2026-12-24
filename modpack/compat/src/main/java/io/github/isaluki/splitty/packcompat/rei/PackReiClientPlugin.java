package io.github.isaluki.splitty.packcompat.rei;

import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.entry.EntryRegistry;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class PackReiClientPlugin implements REIClientPlugin {
	@Override
	public void registerCategories(CategoryRegistry registry) {
		for (Station station : Station.ALL) {
			registry.add(new StationCategory(station));
			for (String block : station.blocks()) {
				BuiltInRegistries.ITEM.getOptional(Identifier.parse(block))
					.ifPresent(item -> registry.addWorkstations(station.category(), EntryStacks.of(item)));
			}
		}
	}

	@Override
	public void registerEntries(EntryRegistry registry) {
		// Its recipes moved to Brewin' and Chewin's keg.
		registry.removeEntryIf(entry -> entry.getValue() instanceof ItemStack stack
			&& BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals("hearthandharvest:keg"));
	}
}
