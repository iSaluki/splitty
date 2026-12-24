package alabaster.crabbersdelight.client.rei;

import java.util.List;
import java.util.Optional;

import alabaster.crabbersdelight.CrabbersDelight;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.Display;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/** What a crab trap may catch with a bait, or without when there is no input. */
record CrabTrapDisplay(List<EntryIngredient> bait, List<EntryIngredient> results) implements Display {
	static final CategoryIdentifier<CrabTrapDisplay> CATEGORY = CategoryIdentifier.of(CrabbersDelight.MOD_ID, "crab_trap_loot");

	@Override
	public List<EntryIngredient> getInputEntries() {
		return bait;
	}

	@Override
	public List<EntryIngredient> getOutputEntries() {
		return results;
	}

	@Override
	public CategoryIdentifier<?> getCategoryIdentifier() {
		return CATEGORY;
	}

	@Override
	public Optional<Identifier> getDisplayLocation() {
		return Optional.empty();
	}

	/** Only ever made on the client. */
	@Override
	public @Nullable DisplaySerializer<? extends Display> getSerializer() {
		return null;
	}
}
