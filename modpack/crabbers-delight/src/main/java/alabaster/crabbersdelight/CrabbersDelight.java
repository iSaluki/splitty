package alabaster.crabbersdelight;

import alabaster.crabbersdelight.fishing.FishingEvents;
import alabaster.crabbersdelight.fishing.FishingSpots;
import alabaster.crabbersdelight.item.CrabClawItem;
import alabaster.crabbersdelight.item.NoteNetworking;
import alabaster.crabbersdelight.recipe.BottledNoteRecipe;
import alabaster.crabbersdelight.recipe.NoteCloningRecipe;
import alabaster.crabbersdelight.world.BottleMessage;
import alabaster.crabbersdelight.world.ModWorld;
import alabaster.crabbersdelight.world.WorldEvents;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class CrabbersDelight implements ModInitializer {
	public static final String MOD_ID = "crabbersdelight";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModComponents.init();
		ModEntities.init();
		ModBlocks.init();
		ModItems.init();
		ModBlockEntities.init();
		ModFluids.init();
		ModMenus.init();
		ModPotions.init();
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, id("note_cloning"), NoteCloningRecipe.SERIALIZER);
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, id("bottled_note"), BottledNoteRecipe.SERIALIZER);
		DynamicRegistries.registerSynced(BottleMessage.REGISTRY, BottleMessage.CODEC);
		// The original registers its tab under Farmer's Delight's name.
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("farmersdelight"), FabricCreativeModeTab.builder()
				.icon(() -> new ItemStack(ModItems.RAW_CRAB))
				.title(Component.translatable("itemGroup.crabbersdelight"))
				.displayItems((params, output) -> ModItems.ALL.forEach(output::accept))
				.build());
		ModWorld.init();
		WorldEvents.init();
		FishingEvents.init();
		FishingSpots.init();
		CrabClawItem.initEvents();
		NoteNetworking.init();
		// Replaces recipes of other mods, so it has to come after them.
		ResourceLoader.registerBuiltinPack(id("overrides"), FabricLoader.getInstance().getModContainer(MOD_ID).orElseThrow(),
				Component.literal("Crabber's Delight: changes to other mods"), PackActivationType.ALWAYS_ENABLED);
	}
}
