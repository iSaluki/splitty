package cn.foggyhillside.ends_delight.client;

import cn.foggyhillside.ends_delight.EndsDelight;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import vectorwing.farmersdelight.client.renderer.DefaultStoveRenderer;

public final class EndsDelightClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BlockEntityRenderers.register(EndsDelight.END_STOVE, DefaultStoveRenderer::new);
	}
}
