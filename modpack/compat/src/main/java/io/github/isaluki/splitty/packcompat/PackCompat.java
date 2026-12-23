package io.github.isaluki.splitty.packcompat;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import vectorwing.farmersdelight.common.block.CabinetBlock;
import vectorwing.farmersdelight.common.registry.ModBlockEntityTypes;

/** Glue between the pack's mods. Everything but the cabinets is data; see modpack/README.md. */
public final class PackCompat implements ModInitializer {
	public static final String MOD_ID = "splitty_pack_compat";

	private static final List<String> BOP_WOODS = List.of("fir", "pine", "maple", "redwood", "mahogany", "jacaranda",
		"palm", "willow", "dead", "magic", "umbran", "hellbark", "empyreal", "origin_oak");

	@Override
	public void onInitialize() {
		List<Item> cabinets = new ArrayList<>();
		for (String wood : BOP_WOODS) {
			Identifier id = id(wood + "_cabinet");
			Block block = Registry.register(BuiltInRegistries.BLOCK, id, new CabinetBlock(
				BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL).setId(ResourceKey.create(Registries.BLOCK, id))));
			ModBlockEntityTypes.CABINET.get().addValidBlock(block);
			cabinets.add(Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(block, new Item.Properties()
				.useBlockDescriptionPrefix()
				.setId(ResourceKey.create(Registries.ITEM, id)))));
		}

		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("cabinets"), FabricCreativeModeTab.builder()
			.title(Component.translatable("itemGroup.splitty_pack_compat"))
			.icon(() -> new ItemStack(cabinets.getFirst()))
			.displayItems((context, output) -> cabinets.forEach(output::accept))
			.build());

		// PackRepositoryMixin keeps these packs above every other mod's data.
		registerOverrides("overrides", "Splitty Pack Compat overrides");

		// Delightful ships Brewin' and Chewin' recipes in the pre-4.5 format. One unreadable recipe
		// aborts world creation, so this pack replaces them.
		FabricLoader loader = FabricLoader.getInstance();
		if (loader.isModLoaded("delightful") && loader.isModLoaded("brewinandchewin")) {
			registerOverrides("delightful_brewin", "Delightful x Brewin' and Chewin' fixes");
		}
	}

	private static void registerOverrides(String path, String name) {
		ResourceLoader.registerBuiltinPack(id(path), FabricLoader.getInstance().getModContainer(MOD_ID).orElseThrow(),
			Component.literal(name), PackActivationType.ALWAYS_ENABLED);
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
