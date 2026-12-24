package alabaster.crabbersdelight.client.rei;

import java.util.ArrayList;
import java.util.List;

import alabaster.crabbersdelight.ModItems;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Slot;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.network.chat.Component;

class CrabTrapCategory implements DisplayCategory<CrabTrapDisplay> {
	private static final int COLUMNS = 5;
	private static final int ROWS = 2;

	@Override
	public CategoryIdentifier<CrabTrapDisplay> getCategoryIdentifier() {
		return CrabTrapDisplay.CATEGORY;
	}

	@Override
	public Component getTitle() {
		return Component.translatable("block.crabbersdelight.crab_trap");
	}

	@Override
	public Renderer getIcon() {
		return EntryStacks.of(ModItems.CRAB_TRAP);
	}

	@Override
	public int getDisplayHeight() {
		return ROWS * 18 + 10;
	}

	@Override
	public List<Widget> setupDisplay(CrabTrapDisplay display, Rectangle bounds) {
		List<Widget> widgets = new ArrayList<>();
		widgets.add(Widgets.createRecipeBase(bounds));
		int left = bounds.getCenterX() - (COLUMNS * 18 + 50) / 2;
		int top = bounds.y + 6;
		Slot bait = Widgets.createSlot(new Point(left, top + 9)).markInput();
		if (!display.bait().isEmpty()) {
			bait.entries(display.bait().getFirst());
		}
		widgets.add(bait);
		widgets.add(Widgets.createArrow(new Point(left + 21, top + 8)));
		for (int i = 0; i < COLUMNS * ROWS; i++) {
			Slot slot = Widgets.createSlot(new Point(left + 51 + i % COLUMNS * 18, top + i / COLUMNS * 18)).markOutput();
			if (i < display.results().size()) {
				slot.entries(display.results().get(i));
			}
			widgets.add(slot);
		}
		return widgets;
	}
}
