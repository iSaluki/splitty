package io.github.isaluki.splitty.packcompat.controller;

import dev.isxander.controlify.api.contextual.BuiltinContextualDomains;
import dev.isxander.controlify.api.contextual.Context;
import dev.isxander.controlify.api.contextual.ContextualDomain;
import dev.isxander.controlify.api.contextual.ContextualEvents;
import dev.isxander.controlify.api.contextual.ContextualStateSink;
import dev.isxander.controlify.api.contextual.GuideInstance;
import dev.isxander.controlify.api.contextual.GuideVerbosity;
import dev.isxander.controlify.api.controller.Controller;
import dev.isxander.controlify.api.screenop.ScreenBehaviour;
import dev.isxander.controlify.api.screenop.ScreenContext;
import dev.isxander.controlify.api.screenop.ScreenopEvents;
import dev.isxander.controlify.impl.controller.ControllerImpl;
import me.shedaniel.rei.impl.client.gui.screen.AbstractDisplayViewingScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Button hints. The texts are in assets/.../controller/contextual/guide/. */
final class ReiGuide {
	private static ContextualDomain<RecipeViewContext> recipeView;

	private ReiGuide() {
	}

	private record RecipeViewContext(Controller controller) implements Context {
		@Override
		public GuideVerbosity verbosity() {
			return controller.guideVerbosity();
		}
	}

	static void register() {
		ContextualEvents.REGISTER_DOMAINS.subscribeForever(registry -> {
			BuiltinContextualDomains.CONTAINER.registerContributor((context, sink) -> contribute(sink));
			recipeView = registry.register(ReiActions.id("rei_recipe_view"), (context, sink) -> contribute(sink));
		});
		ScreenopEvents.REGISTER_SCREEN_BEHAVIOURS.subscribeForever(registry ->
			registry.register(AbstractDisplayViewingScreen.class, RecipeViewGuide::new));
	}

	private static void contribute(ContextualStateSink sink) {
		sink.contributeFact(ReiActions.id("shown"), ReiView.isShown());
		sink.contributeFact(ReiActions.id("over_list"), ReiView.isOverList());
		sink.contributeFact(ReiActions.id("over_entry"), ReiView.hoveredEntry() != null);
		sink.contributeFact(ReiActions.id("over_container_item"), ReiView.isOverContainerItem());
	}

	private static final class RecipeViewGuide implements ScreenBehaviour {
		private final ScreenContext<?> context;
		private final GuideInstance<RecipeViewContext> guide = recipeView.createGuideInstance(Minecraft.getInstance().font);

		private RecipeViewGuide(ScreenContext<?> context) {
			this.context = context;
		}

		@Override
		public void extractRenderState(GuiGraphicsExtractor graphics, float tickDelta, Controller controller, Runnable next) {
			next.run();
			var settings = ((ControllerImpl) controller).settings().generic.guide;
			if (context.inputMode().isController() && settings.showScreenGuides) {
				guide.update(new RecipeViewContext(controller));
				guide.extractRenderState(graphics, true, false, settings.screenGuiScale);
			}
		}
	}
}
