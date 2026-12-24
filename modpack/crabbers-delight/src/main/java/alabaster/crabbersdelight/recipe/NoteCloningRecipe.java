package alabaster.crabbersdelight.recipe;

import alabaster.crabbersdelight.ModComponents;
import alabaster.crabbersdelight.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.NonNullList;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** Copies a signed note onto each unsigned one, like written books. */
public class NoteCloningRecipe extends CustomRecipe {
	private static final NoteCloningRecipe INSTANCE = new NoteCloningRecipe();
	public static final RecipeSerializer<NoteCloningRecipe> SERIALIZER =
			new RecipeSerializer<>(MapCodec.unit(INSTANCE), StreamCodec.unit(INSTANCE));

	@Override
	public boolean matches(CraftingInput input, Level level) {
		return !assemble(input).isEmpty();
	}

	@Override
	public ItemStack assemble(CraftingInput input) {
		ModComponents.SignedNote note = null;
		int copies = 0;
		for (ItemStack stack : input.items()) {
			if (stack.is(ModItems.NOTE)) {
				copies++;
			} else if (note == null && stack.has(ModComponents.SIGNED_NOTE) && stack.is(ModItems.SIGNED_NOTE)) {
				note = stack.get(ModComponents.SIGNED_NOTE);
			} else if (!stack.isEmpty()) {
				return ItemStack.EMPTY;
			}
		}
		ModComponents.SignedNote copy = note == null ? null : note.copy();
		if (copy == null || copies == 0) {
			return ItemStack.EMPTY;
		}
		ItemStack result = new ItemStack(ModItems.SIGNED_NOTE, copies);
		result.set(ModComponents.SIGNED_NOTE, copy);
		return result;
	}

	@Override
	public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
		NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
		for (int i = 0; i < remaining.size(); i++) {
			if (input.getItem(i).is(ModItems.SIGNED_NOTE)) {
				remaining.set(i, input.getItem(i).copyWithCount(1));
			}
		}
		return remaining;
	}

	@Override
	public RecipeSerializer<NoteCloningRecipe> getSerializer() {
		return SERIALIZER;
	}
}
