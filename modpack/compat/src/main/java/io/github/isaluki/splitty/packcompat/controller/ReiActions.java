package io.github.isaluki.splitty.packcompat.controller;

import dev.isxander.controlify.api.action.ActionAccessor;
import dev.isxander.controlify.api.action.ActionEvents;
import dev.isxander.controlify.api.action.ActionLayerMode;
import dev.isxander.controlify.api.action.ActionLayerRegistry;
import dev.isxander.controlify.api.action.ActionSpec;
import dev.isxander.controlify.api.action.ActionSpecRegistry;
import dev.isxander.controlify.api.action.BuiltinActionLayers;
import io.github.isaluki.splitty.packcompat.PackCompat;
import java.util.function.BooleanSupplier;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * The buttons for REI. Each layer is only active where its buttons make sense and hides Controlify's
 * own use of those buttons there. Default buttons are in assets/controlify/controller/.
 */
final class ReiActions {
	/** A recipe or usage screen. */
	private static final Identifier RECIPE_VIEW = id("rei_recipe_view");
	/** The cursor is over the item list or the favourites. */
	private static final Identifier LIST = id("rei_list");
	/** LB and RB turn the item list's pages from anywhere in a container that doesn't need them. */
	private static final Identifier LIST_PAGES = id("rei_list_pages");
	/** The cursor is over one of REI's items. */
	private static final Identifier ENTRY = id("rei_entry");
	/** The cursor is over an item in a container, or over one of REI's items there. */
	private static final Identifier CONTAINER_ITEM = id("rei_container_item");
	/** Any screen that shows REI. */
	private static final Identifier SCREEN = id("rei_screen");

	static ActionAccessor scrollUp;
	static ActionAccessor scrollDown;
	static ActionAccessor listPrevious;
	static ActionAccessor listNext;
	static ActionAccessor recipes;
	static ActionAccessor usages;
	static ActionAccessor favourite;
	static ActionAccessor search;
	static ActionAccessor tabPrevious;
	static ActionAccessor tabNext;
	static ActionAccessor recipePrevious;
	static ActionAccessor recipeNext;
	static ActionAccessor back;

	private ReiActions() {
	}

	static void register() {
		ActionEvents.REGISTER_LAYERS.subscribeForever(ReiActions::registerLayers);
		ActionEvents.REGISTER_ACTIONS.subscribeForever(ReiActions::registerActions);
	}

	private static void registerLayers(ActionLayerRegistry registry) {
		layer(registry, SCREEN, BuiltinActionLayers.V_MOUSE_CURSOR, ReiView::isShown);
		layer(registry, LIST_PAGES, SCREEN, ReiView::canPageList);
		layer(registry, LIST, LIST_PAGES, ReiView::isOverList);
		layer(registry, CONTAINER_ITEM, LIST, ReiView::isOverContainerItem);
		layer(registry, ENTRY, CONTAINER_ITEM, () -> ReiView.hoveredEntry() != null);
		layer(registry, RECIPE_VIEW, ENTRY, ReiView::isRecipeView);
	}

	private static void layer(ActionLayerRegistry registry, Identifier id, Identifier above, BooleanSupplier active) {
		registry.layer(id)
			.mode(ActionLayerMode.OVERLAY)
			.requires(BuiltinActionLayers.V_MOUSE_CURSOR)
			.above(above)
			.activeWhen(minecraft -> active.getAsBoolean())
			.register();
	}

	private static void registerActions(ActionSpecRegistry registry) {
		scrollUp = action(registry, "rei_scroll_up", LIST, RECIPE_VIEW);
		scrollDown = action(registry, "rei_scroll_down", LIST, RECIPE_VIEW);
		listPrevious = action(registry, "rei_list_previous", LIST_PAGES);
		listNext = action(registry, "rei_list_next", LIST_PAGES);
		recipes = action(registry, "rei_recipes", CONTAINER_ITEM);
		usages = action(registry, "rei_usages", CONTAINER_ITEM);
		favourite = action(registry, "rei_favourite", ENTRY);
		search = action(registry, "rei_search", SCREEN);
		tabPrevious = action(registry, "rei_tab_previous", RECIPE_VIEW);
		tabNext = action(registry, "rei_tab_next", RECIPE_VIEW);
		recipePrevious = action(registry, "rei_recipe_previous", RECIPE_VIEW);
		recipeNext = action(registry, "rei_recipe_next", RECIPE_VIEW);
		back = action(registry, "rei_back", RECIPE_VIEW);
	}

	private static ActionAccessor action(ActionSpecRegistry registry, String path, Identifier... layers) {
		return registry.register(ActionSpec.builder()
			.id(id(path))
			.category(Component.translatable("splitty_pack_compat.controller.rei"))
			.layer(layers)
			.build());
	}

	static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(PackCompat.MOD_ID, path);
	}
}
