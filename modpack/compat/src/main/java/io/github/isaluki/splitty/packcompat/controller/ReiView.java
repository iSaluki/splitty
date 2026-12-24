package io.github.isaluki.splitty.packcompat.controller;

import java.util.List;
import me.shedaniel.math.Point;
import me.shedaniel.rei.RoughlyEnoughItemsCoreClient;
import me.shedaniel.rei.api.client.REIRuntime;
import me.shedaniel.rei.api.client.registry.screen.ScreenRegistry;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.common.entry.EntryStack;
import me.shedaniel.rei.impl.client.gui.ScreenOverlayImpl;
import me.shedaniel.rei.impl.client.gui.screen.AbstractDisplayViewingScreen;
import me.shedaniel.rei.impl.client.gui.widget.EntryWidget;
import me.shedaniel.rei.impl.client.gui.widget.favorites.FavoritesListWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.jspecify.annotations.Nullable;

/** What REI shows on the current screen, and what the cursor is over. */
final class ReiView {
	private ReiView() {
	}

	private static @Nullable Screen screen() {
		return Minecraft.getInstance().gui.screen();
	}

	static Point cursor() {
		Minecraft minecraft = Minecraft.getInstance();
		return new Point(minecraft.mouseHandler.getScaledXPos(minecraft.getWindow()),
			minecraft.mouseHandler.getScaledYPos(minecraft.getWindow()));
	}

	static boolean isRecipeView() {
		return screen() instanceof AbstractDisplayViewingScreen;
	}

	/** REI's item list is on this screen and has been laid out. */
	static boolean isShown() {
		Screen screen = screen();
		if (!(screen instanceof AbstractContainerScreen<?>) && !(screen instanceof AbstractDisplayViewingScreen)) {
			return false;
		}
		return !RoughlyEnoughItemsCoreClient.shouldReturn(screen)
			&& REIRuntime.getInstance().isOverlayVisible()
			&& ScreenOverlayImpl.getInstance().getBounds() != null
			&& !ScreenOverlayImpl.getInstance().children().isEmpty();
	}

	static boolean isOverList() {
		if (!isShown()) {
			return false;
		}
		Point cursor = cursor();
		FavoritesListWidget favourites = ScreenOverlayImpl.getFavoritesListWidget();
		return ScreenOverlayImpl.getInstance().isInside(cursor)
			|| favourites != null && favourites.getBounds().contains(cursor);
	}

	/** The creative inventory and the recipe book turn their own pages with the same buttons. */
	static boolean canPageList() {
		return isOverList() || isShown() && !isRecipeView() && !(screen() instanceof CreativeModeInventoryScreen) && !isRecipeBookOpen();
	}

	static boolean isOverContainerItem() {
		return screen() instanceof AbstractContainerScreen<?> container && isShown()
			&& container.getMenu().getCarried().isEmpty()
			&& (hoveredEntry() != null || !isRecipeBookOpen() && hoveredItem() != null);
	}

	private static boolean isRecipeBookOpen() {
		for (GuiEventListener child : screen().children()) {
			if (child instanceof RecipeBookComponent<?> book && book.isVisible()) {
				return true;
			}
		}
		return false;
	}

	/** The item under the cursor, in REI or in a container slot. */
	static @Nullable EntryStack<?> hoveredItem() {
		EntryWidget entry = hoveredEntry();
		if (entry != null) {
			return entry.getCurrentEntry().copy();
		}
		Screen screen = screen();
		EntryStack<?> stack = screen == null ? null : ScreenRegistry.getInstance().getFocusedStack(screen, cursor());
		return stack == null || stack.isEmpty() ? null : stack.copy();
	}

	static @Nullable EntryWidget hoveredEntry() {
		if (!isShown()) {
			return null;
		}
		Point cursor = cursor();
		EntryWidget entry = null;
		if (screen() instanceof AbstractDisplayViewingScreen screen) {
			entry = entryAt(screen.children(), cursor);
		}
		return entry != null ? entry : entryAt(ScreenOverlayImpl.getInstance().children(), cursor);
	}

	private static @Nullable EntryWidget entryAt(List<? extends GuiEventListener> widgets, Point cursor) {
		for (EntryWidget widget : Widgets.<EntryWidget>walk(widgets, EntryWidget.class::isInstance)) {
			if (widget.containsMouse(cursor) && !widget.getCurrentEntry().isEmpty()) {
				return widget;
			}
		}
		return null;
	}
}
