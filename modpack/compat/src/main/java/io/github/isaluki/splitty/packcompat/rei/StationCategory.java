package io.github.isaluki.splitty.packcompat.rei;

import java.util.ArrayList;
import java.util.List;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

final class StationCategory implements DisplayCategory<StationDisplay> {
	private static final int SLOT = 18;
	private static final int COLUMNS = 4;

	private final Station station;

	StationCategory(Station station) {
		this.station = station;
	}

	@Override
	public CategoryIdentifier<? extends StationDisplay> getCategoryIdentifier() {
		return station.category();
	}

	@Override
	public Component getTitle() {
		return station.title();
	}

	@Override
	public Renderer getIcon() {
		return EntryStacks.of(BuiltInRegistries.ITEM.getValue(Identifier.parse(station.blocks().getFirst())));
	}

	@Override
	public int getDisplayHeight() {
		return 78;
	}

	@Override
	public int getDisplayWidth(StationDisplay display) {
		return 154;
	}

	@Override
	public List<Widget> setupDisplay(StationDisplay display, Rectangle bounds) {
		List<Widget> widgets = new ArrayList<>();
		widgets.add(Widgets.createRecipeBase(bounds));

		List<EntryIngredient> inputs = display.getInputEntries();
		int left = bounds.x + 7;
		int middle = bounds.y + 33;
		int rows = (inputs.size() + COLUMNS - 1) / COLUMNS;
		int top = middle - rows * SLOT / 2 + 1;
		for (int i = 0; i < inputs.size(); i++) {
			widgets.add(Widgets.createSlot(new Point(left + i % COLUMNS * SLOT, top + i / COLUMNS * SLOT))
				.entries(inputs.get(i)).markInput());
		}

		widgets.add(Widgets.createArrow(new Point(left + COLUMNS * SLOT + 2, middle - 8)));

		List<EntryIngredient> outputs = display.getOutputEntries();
		int right = left + COLUMNS * SLOT + 31;
		for (int i = 0; i < outputs.size(); i++) {
			widgets.add(Widgets.createSlot(new Point(right + i * SLOT, middle - 7)).entries(outputs.get(i)).markOutput());
		}

		widgets.add(Widgets.createLabel(new Point(bounds.getCenterX(), bounds.getMaxY() - 13), display.note)
			.noShadow().color(0xFF404040, 0xFFBBBBBB));
		return widgets;
	}
}
