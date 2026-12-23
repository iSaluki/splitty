package net.mehdinoui.veggiesdelight;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** Two sweet potatoes, one wheat and a water bucket (which is given back) make three doughs. */
public final class SweetPotatoDoughRecipe extends CustomRecipe {
	private static final TagKey<Item> SWEET_POTATOES =
			TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "crops/sweet_potato"));
	private static final SweetPotatoDoughRecipe INSTANCE = new SweetPotatoDoughRecipe();
	public static final RecipeSerializer<SweetPotatoDoughRecipe> SERIALIZER = new RecipeSerializer<>(
			MapCodec.unit(INSTANCE), StreamCodec.<RegistryFriendlyByteBuf, SweetPotatoDoughRecipe>unit(INSTANCE));

	@Override
	public boolean matches(CraftingInput input, Level level) {
		int sweetPotatoes = 0;
		int wheat = 0;
		int water = 0;
		for (int i = 0; i < input.size(); i++) {
			ItemStack stack = input.getItem(i);
			if (stack.isEmpty()) {
				continue;
			}
			if (stack.is(SWEET_POTATOES)) {
				sweetPotatoes++;
			} else if (stack.is(Items.WHEAT)) {
				wheat++;
			} else if (stack.is(ConventionalItemTags.WATER_BUCKETS)) {
				water++;
			} else {
				return false;
			}
		}
		return sweetPotatoes == 2 && wheat == 1 && water == 1;
	}

	@Override
	public ItemStack assemble(CraftingInput input) {
		return new ItemStack(ModItems.SWEET_POTATO_DOUGH, 3);
	}

	@Override
	public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
		NonNullList<ItemStack> remainders = NonNullList.withSize(input.size(), ItemStack.EMPTY);
		for (int i = 0; i < remainders.size(); i++) {
			ItemStack stack = input.getItem(i);
			if (stack.is(ConventionalItemTags.WATER_BUCKETS)) {
				remainders.set(i, stack.copyWithCount(1));
			}
		}
		return remainders;
	}

	@Override
	public RecipeSerializer<SweetPotatoDoughRecipe> getSerializer() {
		return SERIALIZER;
	}
}
