package net.mehdinoui.veggiesdelight;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.VillagerFood;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

public final class VeggiesDelight implements ModInitializer {
	public static final String MOD_ID = "veggiesdelight";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModBlocks.init();
		ModItems.init();
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, id("crafting_special_sweet_potato_dough"),
				SweetPotatoDoughRecipe.SERIALIZER);
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("veggiesdelight_tab"), FabricCreativeModeTab.builder()
				.icon(() -> new ItemStack(ModItems.BELLPEPPER))
				.title(Component.translatable("creativetab.veggiesdelight_tab"))
				.displayItems((params, output) -> {
					for (Item item : TAB_ITEMS) {
						output.accept(item);
					}
				})
				.build());
		registerItemComponents();
		ModWorld.init();
		ChestLoot.init();
	}

	private static void registerItemComponents() {
		DefaultItemComponentEvents.MODIFY.register(context -> {
			compostable(context, ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH,
					ModItems.BEETROOT_BROWNIE, ModItems.CARROT_CAKE_SLICE, ModItems.POTATO_NOODLE,
					ModItems.RAW_VEGETARIAN_PATTY, ModItems.SWEET_POTATO_CUPCAKE, ModItems.SWEET_POTATO_DOUGH,
					ModItems.SWEET_POTATO_PIE_SLICE, ModItems.UNCOOKED_MHADJEB, ModItems.VEGAN_PIZZA_SLICE,
					ModItems.ZUCCHINI_QUICHE_SLICE);
			compostable(context, ContextIntProviders.COMPOSTABLE_ALWAYS_ADD_ONE,
					ModItems.BEETROOT_BROWNIE_TRAY, ModItems.CARROT_CAKE, ModItems.SWEET_POTATO_PIE, ModItems.VEGAN_PIZZA,
					ModItems.ZUCCHINI_QUICHE);
			compostable(context, ContextIntProviders.COMPOSTABLE_MEDIUM,
					ModItems.BELLPEPPER, ModItems.BROCCOLI, ModItems.CAULIFLOWER, ModItems.GARLIC, ModItems.MATURE_DANDELION,
					ModItems.SWEET_POTATO, ModItems.TURNIP, ModItems.WILD_BELLPEPPERS, ModItems.WILD_BROCCOLI,
					ModItems.WILD_CAULIFLOWERS, ModItems.WILD_GARLIC, ModItems.WILD_SWEET_POTATOES, ModItems.WILD_TURNIPS,
					ModItems.WILD_ZUCCHINIS, ModItems.ZUCCHINI);
			compostable(context, ContextIntProviders.COMPOSTABLE_LOW,
					ModItems.BELLPEPPER_SEEDS, ModItems.BROCCOLI_SEEDS, ModItems.CAULIFLOWER_FLORET,
					ModItems.CAULIFLOWER_SEEDS, ModItems.DANDELION_LEAF, ModItems.TURNIP_SEEDS, ModItems.ZUCCHINI_SEEDS,
					ModItems.GARLIC_CLOVE);

			context.modify(ModItems.CAULIFLOWER_BREAD, builder -> builder.set(DataComponents.VILLAGER_FOOD, new VillagerFood(4)));
			for (Item item : VILLAGER_VEGETABLES) {
				context.modify(item, builder -> builder.set(DataComponents.VILLAGER_FOOD, new VillagerFood(1)));
			}
		});
	}

	private static void compostable(DefaultItemComponentEvents.ModifyContext context,
			ResourceKey<ContextIntProvider> layers, Item... items) {
		Compostable compostable = new Compostable(layers);
		for (Item item : items) {
			context.modify(item, builder -> builder.set(DataComponents.COMPOSTABLE, compostable));
		}
	}

	private static final Item[] VILLAGER_VEGETABLES = {
			ModItems.BELLPEPPER, ModItems.BROCCOLI, ModItems.CAULIFLOWER, ModItems.GARLIC, ModItems.GARLIC_CLOVE,
			ModItems.SWEET_POTATO, ModItems.TURNIP, ModItems.ZUCCHINI, ModItems.ZUCCHINI_SLICE
	};

	private static final Item[] TAB_ITEMS = {
			ModItems.BELLPEPPER_CRATE, ModItems.BROCCOLI_CRATE, ModItems.CAULIFLOWER_CRATE, ModItems.GARLIC_CRATE,
			ModItems.SWEET_POTATO_CRATE, ModItems.TURNIP_CRATE, ModItems.ZUCCHINI_CRATE, ModItems.MATURE_DANDELION,
			ModItems.WILD_BELLPEPPERS, ModItems.WILD_BROCCOLI, ModItems.WILD_CAULIFLOWERS, ModItems.WILD_GARLIC,
			ModItems.WILD_SWEET_POTATOES, ModItems.WILD_TURNIPS, ModItems.WILD_ZUCCHINIS, ModItems.DANDELION_LEAF,
			ModItems.BELLPEPPER, ModItems.BROCCOLI, ModItems.CAULIFLOWER, ModItems.GARLIC, ModItems.SWEET_POTATO,
			ModItems.TURNIP, ModItems.ZUCCHINI, ModItems.BELLPEPPER_SEEDS, ModItems.BROCCOLI_SEEDS,
			ModItems.CAULIFLOWER_SEEDS, ModItems.TURNIP_SEEDS, ModItems.ZUCCHINI_SEEDS, ModItems.CARROT_JUICE,
			ModItems.DANDELION_JUICE, ModItems.TURNIP_WATER, ModItems.FERMENTED_GARLIC_HONEY,
			ModItems.SMOKED_BELLPEPPER, ModItems.BAKED_SWEET_POTATO, ModItems.CAULIFLOWER_FLORET,
			ModItems.ROASTED_CAULIFLOWER_FLORET, ModItems.GARLIC_CLOVE, ModItems.ROASTED_GARLIC_CLOVE,
			ModItems.ZUCCHINI_SLICE, ModItems.ROASTED_ZUCCHINI, ModItems.POTATO_NOODLE, ModItems.SWEET_POTATO_DOUGH,
			ModItems.RAW_VEGETARIAN_PATTY, ModItems.COOKED_VEGETARIAN_PATTY, ModItems.BEETROOT_BROWNIE_TRAY,
			ModItems.BEETROOT_BROWNIE, ModItems.CARROT_CAKE, ModItems.CARROT_CAKE_SLICE, ModItems.SWEET_POTATO_PIE,
			ModItems.SWEET_POTATO_PIE_SLICE, ModItems.SWEET_POTATO_CUPCAKE, ModItems.SWEET_POTATO_PANCAKES,
			ModItems.BROCCOLI_SALAD, ModItems.CESAR_SALAD, ModItems.COLESLAW, ModItems.TURNIP_SALAD,
			ModItems.CAULIFLOWER_BREAD, ModItems.GARLIC_BREAD, ModItems.GARLIC_STUFFED_MUSHROOMS,
			ModItems.TURNIP_MUTTON_SKEWER, ModItems.CHICKEN_FAJITAS_WRAP, ModItems.VEGETABLES_WRAP,
			ModItems.VEGETARIAN_BURGER, ModItems.ZUCCHINI_SANDWICH, ModItems.UNCOOKED_MHADJEB, ModItems.MHADJEB,
			ModItems.VEGAN_PIZZA, ModItems.VEGAN_PIZZA_SLICE, ModItems.ZUCCHINI_QUICHE, ModItems.ZUCCHINI_QUICHE_SLICE,
			ModItems.STUFFED_ZUCCHINI_BOAT, ModItems.BROCCOLI_SOUP, ModItems.CAULIFLOWER_SOUP,
			ModItems.GARLIC_CHICKEN_STEW, ModItems.TURNIP_BEEF_STEW, ModItems.CACCIATORE, ModItems.MASHED_POTATOES,
			ModItems.POTATO_NOODLES, ModItems.DANDELION_AND_EGGS, ModItems.CAULIFLOWER_KUKU, ModItems.TURNIP_CAKE,
			ModItems.RICE_AND_VEGETABLES, ModItems.ROASTED_VEGETABLES, ModItems.SHAKSHOUKA,
			ModItems.PASTA_WITH_BROCCOLI, ModItems.GARLIC_RICE_WITH_CAULIFLOWER, ModItems.STEAK_AND_BROCCOLI,
			ModItems.FISH_AND_CHIPS, ModItems.GARLIC_BAKED_COD, ModItems.STUFFED_ZUCCHINIS, ModItems.LASAGNA_PAN,
			ModItems.LASAGNA_SLICE, ModItems.STUFFED_BELLPEPPERS_BLOCK, ModItems.STUFFED_BELLPEPPER
	};
}
