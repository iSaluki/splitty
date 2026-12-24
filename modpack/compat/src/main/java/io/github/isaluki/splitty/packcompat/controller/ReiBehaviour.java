package io.github.isaluki.splitty.packcompat.controller;

import com.mojang.blaze3d.platform.Window;
import dev.isxander.controlify.api.action.ActionAccessor;
import dev.isxander.controlify.api.controller.Controller;
import dev.isxander.controlify.api.screenop.ScreenBehaviour;
import dev.isxander.controlify.api.screenop.ScreenContext;
import dev.isxander.controlify.api.screenop.ScreenopEvents;
import dev.isxander.controlify.api.screenop.SnapPoint;
import dev.isxander.controlify.api.screenop.VirtualMouseMode;
import dev.isxander.controlify.impl.gui.keyboard.KeyboardOverlayScreen;
import dev.isxander.controlify.impl.screenop.VirtualMouseState;
import java.util.List;
import java.util.function.Consumer;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.config.ConfigObject;
import me.shedaniel.rei.api.client.favorites.FavoriteEntry;
import me.shedaniel.rei.api.client.gui.widgets.Button;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.view.ViewSearchBuilder;
import me.shedaniel.rei.api.common.entry.EntryStack;
import me.shedaniel.rei.impl.client.REIRuntimeImpl;
import me.shedaniel.rei.impl.client.gui.ScreenOverlayImpl;
import me.shedaniel.rei.impl.client.gui.screen.AbstractDisplayViewingScreen;
import me.shedaniel.rei.impl.client.gui.screen.DefaultDisplayViewingScreen;
import me.shedaniel.rei.impl.client.gui.screen.REIScreen;
import me.shedaniel.rei.impl.client.gui.widget.EntryWidget;
import me.shedaniel.rei.impl.client.gui.widget.TabWidget;
import me.shedaniel.rei.impl.client.gui.widget.basewidgets.TextFieldWidget;
import me.shedaniel.rei.impl.client.gui.widget.entrylist.PaginatedEntryListWidget;
import me.shedaniel.rei.impl.client.gui.widget.search.OverlaySearchField;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.joml.Vector2d;
import org.jspecify.annotations.Nullable;

/** Runs the REI buttons, one step at a time, and lets the cursor snap to REI's items and buttons. */
final class ReiBehaviour implements ScreenBehaviour {
	/** Before Controlify's own cursor and container behaviours. */
	private static final int PRIORITY = 110;

	private final ScreenContext<?> context;
	private final Screen screen;
	private final StepRepeater stick = new StepRepeater();
	private boolean searchFocused;
	private boolean cursorPlaced;
	private @Nullable Point lastCursor;

	private ReiBehaviour(ScreenContext<?> context) {
		this.context = context;
		this.screen = context.screen();
	}

	static void register() {
		ScreenopEvents.REGISTER_SCREEN_BEHAVIOURS.subscribeForever(registry -> {
			registry.register(AbstractContainerScreen.class, PRIORITY, ReiBehaviour::new);
			registry.register(AbstractDisplayViewingScreen.class, PRIORITY, ReiBehaviour::new);
			// REI's own screens have nothing Controlify can focus, so they need the cursor.
			registry.register(REIScreen.class, PRIORITY + 1, context -> {
				context.virtualMouse().setMode(VirtualMouseMode.ENABLED);
				return new ScreenBehaviour() {
				};
			});
			registry.register(KeyboardOverlayScreen.class, SearchKeyboard::new);
		});
		ScreenopEvents.REGISTER_ELEMENT_BEHAVIOURS.subscribeForever(event ->
			event.registry().register(TextFieldWidget.class, SearchKeyboard::behaviour));
	}

	@Override
	public void onScreenActiveChanged(boolean active) {
		if (active && context.inputMode().isController() && ReiView.isShown()) {
			REIRuntimeImpl.getSearchField().setFocused(false);
		}
		searchFocused = false;
		cursorPlaced = false;
	}

	@Override
	public void handleNavigation(Controller controller, Runnable next) {
		if (ReiView.isShown() || ReiView.isRecipeView()) {
			placeCursor();
			handleStick(controller);
			handleButtons(controller);
			handleSearch(controller);
		}
		if (isCurrent()) {
			next.run();
		}
	}

	/** Minecraft moves the cursor whenever a screen opens. Coming back to a screen, put it back where it was. */
	private void placeCursor() {
		if (!cursorPlaced) {
			cursorPlaced = true;
			// REI remembers the on-screen keyboard as the last screen, and would go back to that.
			REIRuntimeImpl runtime = REIRuntimeImpl.getInstance();
			runtime.setPreviousScreen(screen instanceof AbstractContainerScreen<?> ? screen : runtime.getPreviousContainerScreen());
			if (lastCursor == null && screen instanceof AbstractDisplayViewingScreen recipes) {
				// Just under the title and page number, where it hides nothing.
				Rectangle bounds = recipes.getBounds();
				lastCursor = new Point(bounds.getCenterX(), bounds.y + 38);
			}
			if (lastCursor != null && context.virtualMouse() instanceof VirtualMouseState mouse) {
				Window window = Minecraft.getInstance().getWindow();
				mouse.snapToPoint(new SnapPoint(lastCursor.x, lastCursor.y, 0), new Vector2d(
					(double) window.getGuiScaledWidth() / window.getScreenWidth(),
					(double) window.getGuiScaledHeight() / window.getScreenHeight()));
			}
		}
		lastCursor = ReiView.cursor();
	}

	private void handleStick(Controller controller) {
		float amount = ReiActions.scrollDown.on(controller).continuous().getContinuous()
			- ReiActions.scrollUp.on(controller).continuous().getContinuous();
		int step = stick.step(amount, System.currentTimeMillis());
		if (step == 0 || stick.isRepeating() && wouldWrap(step)) {
			return;
		}
		if (screen instanceof DefaultDisplayViewingScreen && !ReiView.isOverList()) {
			turnRecipePage(step);
		} else {
			// The same as one notch of a mouse wheel.
			Point cursor = ReiView.cursor();
			if (screen instanceof AbstractDisplayViewingScreen) {
				screen.mouseScrolled(cursor.x, cursor.y, 0, -step);
			} else {
				ScreenOverlayImpl.getInstance().mouseScrolled(cursor.x, cursor.y, 0, -step);
			}
		}
		context.playNavigationHaptic(controller);
	}

	/** Holding the stick stops at the first and last page instead of starting over. */
	private static boolean wouldWrap(int step) {
		if (!(ScreenOverlayImpl.getEntryListWidget() instanceof PaginatedEntryListWidget list)
			|| !ReiView.isShown() || !ScreenOverlayImpl.getInstance().isInside(ReiView.cursor())) {
			return false;
		}
		int page = list.getPage() + step;
		return page < 0 || page >= list.getTotalPages();
	}

	private void handleButtons(Controller controller) {
		repeat(controller, ReiActions.listPrevious, () -> turnListPage(-1));
		repeat(controller, ReiActions.listNext, () -> turnListPage(1));
		press(controller, ReiActions.favourite, ReiBehaviour::toggleFavourite);
		press(controller, ReiActions.recipes, () -> view(true));
		press(controller, ReiActions.usages, () -> view(false));
		if (screen instanceof AbstractDisplayViewingScreen recipes) {
			repeat(controller, ReiActions.tabPrevious, recipes::previousCategory);
			repeat(controller, ReiActions.tabNext, recipes::nextCategory);
			repeat(controller, ReiActions.recipePrevious, () -> turnRecipePage(-1));
			repeat(controller, ReiActions.recipeNext, () -> turnRecipePage(1));
			press(controller, ReiActions.back, ReiBehaviour::back);
		}
	}

	private void repeat(Controller controller, ActionAccessor action, Runnable run) {
		while (isCurrent() && action.on(controller).pulse().consumePulse()) {
			run.run();
			context.playNavigationHaptic(controller);
		}
	}

	private void press(Controller controller, ActionAccessor action, Runnable run) {
		if (isCurrent() && action.on(controller).pulse().consumeAllPulses()) {
			context.playClickSound();
			run.run();
		}
	}

	private boolean isCurrent() {
		return Minecraft.getInstance().gui.screen() == screen;
	}

	private static void turnListPage(int step) {
		if (ScreenOverlayImpl.getEntryListWidget() instanceof PaginatedEntryListWidget list && list.getTotalPages() > 1) {
			list.setPage(Math.floorMod(list.getPage() + step, list.getTotalPages()));
			list.updateEntriesPosition();
		}
	}

	private void turnRecipePage(int step) {
		if (screen instanceof DefaultDisplayViewingScreen recipes && recipes.getCurrentTotalPages() > 1) {
			recipes.page = Math.floorMod(recipes.page + step, recipes.getCurrentTotalPages());
			recipes.init();
		}
	}

	private static void view(boolean recipes) {
		EntryStack<?> stack = ReiView.hoveredItem();
		if (stack != null) {
			ViewSearchBuilder search = ViewSearchBuilder.builder();
			(recipes ? search.addRecipesFor(stack) : search.addUsagesFor(stack)).open();
		}
	}

	private static void toggleFavourite() {
		EntryWidget entry = ReiView.hoveredEntry();
		if (entry == null || !ConfigObject.getInstance().isFavoritesEnabled()) {
			return;
		}
		FavoriteEntry favourite = FavoriteEntry.fromEntryStack(entry.getCurrentEntry().normalize());
		List<FavoriteEntry> favourites = ConfigObject.getInstance().getFavoriteEntries();
		if (favourites.contains(favourite)) {
			favourites.remove(favourite);
		} else if (!favourite.isInvalid()) {
			favourites.add(favourite);
		}
	}

	private static void back() {
		REIRuntimeImpl runtime = REIRuntimeImpl.getInstance();
		if (ReiView.isShown() && ScreenOverlayImpl.getInstance().choosePageWidget != null) {
			ScreenOverlayImpl.getInstance().choosePageWidget = null;
		} else {
			Minecraft.getInstance().setScreenAndShow(
				runtime.hasLastDisplayScreen() ? runtime.getLastDisplayScreen() : runtime.getPreviousScreen());
		}
	}

	/** Opens the on-screen keyboard when the search box is selected, by its button or by clicking it. */
	private void handleSearch(Controller controller) {
		if (!isCurrent() || !ReiView.isShown()) {
			return;
		}
		OverlaySearchField field = REIRuntimeImpl.getSearchField();
		press(controller, ReiActions.search, () -> field.setFocused(true));
		boolean focused = field.isFocused();
		if (focused && !searchFocused) {
			context.tryOpenKeyboard(controller, field);
		}
		searchFocused = focused;
	}

	@Override
	public void collectSnapPoints(Consumer<SnapPoint> output, Runnable next) {
		if (ReiView.isShown()) {
			snapTo(ScreenOverlayImpl.getInstance().children(), output);
		}
		if (screen instanceof AbstractDisplayViewingScreen) {
			snapTo(screen.children(), output);
		}
		next.run();
	}

	private static void snapTo(List<? extends GuiEventListener> widgets, Consumer<SnapPoint> output) {
		for (GuiEventListener widget : Widgets.<GuiEventListener>walk(widgets, ReiBehaviour::isTarget)) {
			Rectangle bounds = switch (widget) {
				case EntryWidget entry -> entry.getBounds();
				case Button button -> button.getBounds();
				case TabWidget tab -> tab.getBounds();
				case TextFieldWidget field -> field.getBounds();
				default -> throw new IllegalStateException();
			};
			output.accept(new SnapPoint(bounds.getCenterX(), bounds.getCenterY(), Math.min(bounds.width, bounds.height) / 2 + 1));
		}
	}

	private static boolean isTarget(GuiEventListener widget) {
		return switch (widget) {
			case EntryWidget entry -> !entry.getCurrentEntry().isEmpty();
			case Button button -> button.isEnabled();
			case TabWidget tab -> tab.isShown() && tab.opacity > 0;
			default -> widget instanceof TextFieldWidget;
		};
	}
}
