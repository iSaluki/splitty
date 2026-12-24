package alabaster.crabbersdelight.recipe;

import alabaster.crabbersdelight.ModComponents;
import alabaster.crabbersdelight.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** A signed note, a glass bottle and optionally some of one item as a present. */
public class BottledNoteRecipe extends CustomRecipe {
	private static final BottledNoteRecipe INSTANCE = new BottledNoteRecipe();
	public static final RecipeSerializer<BottledNoteRecipe> SERIALIZER =
			new RecipeSerializer<>(MapCodec.unit(INSTANCE), StreamCodec.unit(INSTANCE));

	@Override
	public boolean matches(CraftingInput input, Level level) {
		return !assemble(input).isEmpty();
	}

	@Override
	public ItemStack assemble(CraftingInput input) {
		ModComponents.SignedNote note = null;
		boolean bottle = false;
		ItemStack reward = ItemStack.EMPTY;
		for (ItemStack stack : input.items()) {
			if (stack.isEmpty()) {
				continue;
			}
			if (note == null && stack.is(ModItems.SIGNED_NOTE)) {
				note = stack.get(ModComponents.SIGNED_NOTE);
				if (note == null) {
					return ItemStack.EMPTY;
				}
			} else if (!bottle && stack.is(Items.GLASS_BOTTLE)) {
				bottle = true;
			} else if (reward.isEmpty() && ModComponents.canStore(stack) && !stack.has(ModComponents.BOTTLED_NOTE_REWARD)) {
				// Crafting takes one item from each slot.
				reward = stack.copyWithCount(1);
			} else if (!reward.isEmpty() && ItemStack.isSameItemSameComponents(reward, stack)
					&& reward.getCount() < reward.getMaxStackSize()) {
				reward.grow(1);
			} else {
				return ItemStack.EMPTY;
			}
		}
		if (note == null || !bottle) {
			return ItemStack.EMPTY;
		}
		ItemStack result = new ItemStack(ModItems.BOTTLED_NOTE);
		result.set(ModComponents.SIGNED_NOTE, note);
		if (!reward.isEmpty()) {
			result.set(ModComponents.BOTTLED_NOTE_REWARD, new ModComponents.Reward(reward));
		}
		return result;
	}

	@Override
	public RecipeSerializer<BottledNoteRecipe> getSerializer() {
		return SERIALIZER;
	}
}
