package io.github.isaluki.splitty.packcompat.controller;

import dev.isxander.controlify.api.controller.Controller;
import dev.isxander.controlify.api.gui.keyboard.KeyboardLayouts;
import dev.isxander.controlify.api.screenop.ElementBehaviour;
import dev.isxander.controlify.api.screenop.ElementKeyboardBehaviour;
import dev.isxander.controlify.api.screenop.ScreenBehaviour;
import dev.isxander.controlify.api.screenop.ScreenContext;
import java.util.Optional;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.compat.GuiGraphics;
import me.shedaniel.rei.impl.client.REIRuntimeImpl;
import me.shedaniel.rei.impl.client.gui.ScreenOverlayImpl;
import me.shedaniel.rei.impl.client.gui.widget.basewidgets.TextFieldWidget;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;

/** Shows REI's search box and the items found while the on-screen keyboard is open; REI hides them there. */
final class SearchKeyboard implements ScreenBehaviour {
	private static boolean searching;
	private static boolean coversList;

	private final boolean shown;

	SearchKeyboard(ScreenContext<?> context) {
		shown = searching;
		searching = false;
	}

	static ElementBehaviour behaviour(TextFieldWidget field) {
		return new ElementBehaviour() {
			@Override
			public Optional<ElementKeyboardBehaviour> keyboardBehaviour(ScreenContext<?> context) {
				searching = field == REIRuntimeImpl.getSearchField();
				return Optional.of(new ElementKeyboardBehaviour.Handled(
					KeyboardLayouts.SIMPLE, new TextFieldTarget(field), (width, height) -> position(field, width, height)));
			}
		};
	}

	/** Clear of the search box, and of the item list if there is room next to it. */
	private static ScreenRectangle position(TextFieldWidget field, int screenWidth, int screenHeight) {
		int width = Math.min(Math.max(screenWidth * 2 / 5, 300), screenWidth - 4);
		int height = screenHeight * 9 / 20;
		Rectangle box = field.getBounds();
		Rectangle list = ScreenOverlayImpl.getInstance().getBounds();
		int x = Math.max(2, Math.min((screenWidth - width) / 2, list.x > screenWidth / 2 ? list.x - width - 2 : screenWidth));
		coversList = x < list.getMaxX() && x + width > list.x;
		int y = box.y - height - 4;
		return new ScreenRectangle(x, y >= 2 ? y : box.getMaxY() + 4, width, height);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, float tickDelta, Controller controller, Runnable next) {
		next.run();
		if (!shown) {
			return;
		}
		// This draws over the keyboard, so leave out the items if they are in its way.
		if (coversList) {
			REIRuntimeImpl.getSearchField().render(GuiGraphics.of(graphics), -1, -1, tickDelta);
		} else {
			ScreenOverlayImpl.getInstance().renderWidgets(GuiGraphics.of(graphics), -1, -1, tickDelta);
		}
	}
}
