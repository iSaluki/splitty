package alabaster.crabbersdelight.client;

import alabaster.crabbersdelight.CrabbersDelight;
import alabaster.crabbersdelight.ModBlockEntities;
import alabaster.crabbersdelight.ModComponents;
import alabaster.crabbersdelight.ModEntities;
import alabaster.crabbersdelight.ModFluids;
import alabaster.crabbersdelight.ModItems;
import alabaster.crabbersdelight.ModMenus;
import alabaster.crabbersdelight.fishing.FishSize;
import alabaster.crabbersdelight.item.NoteScreens;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.world.level.material.Fluid;

public class CrabbersDelightClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModelLayerRegistry.registerModelLayer(CrabModel.LAYER, CrabModel::createLayer);
		EntityRenderers.register(ModEntities.CRAB, CrabRenderer::new);
		EntityRenderers.register(ModEntities.FISHING_SPOT, FishingSpotRenderer::new);
		EntityRenderers.register(ModEntities.LIFE_PRESERVER_SEAT, NoopRenderer::new);
		EntityRenderers.register(ModEntities.THROWN_BOTTLED_NOTE, ThrownItemRenderer::new);
		BlockEntityRenderers.register(ModBlockEntities.CRAB_TRAP, CrabTrapRenderer::new);
		BlockEntityRenderers.register(ModBlockEntities.FISH_PLAQUE, FishPlaqueRenderer::new);
		ArmorRenderer.register(new LifePreserverRenderer(), ModItems.LIFE_PRESERVER);

		MenuScreens.register(ModMenus.CRAB_TRAP, StorageScreen.CrabTrap::new);
		MenuScreens.register(ModMenus.TACKLE_BOX, StorageScreen.TackleBox::new);
		NoteScreens.opener = new NoteScreen.Opener();

		registerFluid(ModFluids.SEA_PICKLE_JUICE, ModFluids.FLOWING_SEA_PICKLE_JUICE, "sea_pickle_juice");
		registerFluid(ModFluids.COCONUT_MILK, ModFluids.FLOWING_COCONUT_MILK, "coconut_milk");

		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
			FishSize size = stack.get(ModComponents.FISH_SIZE);
			if (size != null) {
				lines.add(Math.min(1, lines.size()), size.getTooltip());
			}
		});
	}

	private static void registerFluid(Fluid still, Fluid flowing, String name) {
		FluidRenderingRegistry.register(still, flowing, new FluidModel.Unbaked(new Material(CrabbersDelight.id("block/" + name + "_still")),
				new Material(CrabbersDelight.id("block/" + name + "_flow")), null, null));
	}
}
