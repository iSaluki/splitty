package net.mehdinoui.veggiesdelight;

import java.util.function.Function;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.block.Block;
import vectorwing.farmersdelight.common.item.ConsumableItem;
import vectorwing.farmersdelight.common.registry.ModEffects;

public final class ModItems {
	public static final Item BELLPEPPER_CRATE = block("bellpepper_crate", ModBlocks.BELLPEPPER_CRATE, new Properties());
	public static final Item BROCCOLI_CRATE = block("broccoli_crate", ModBlocks.BROCCOLI_CRATE, new Properties());
	public static final Item CAULIFLOWER_CRATE = block("cauliflower_crate", ModBlocks.CAULIFLOWER_CRATE, new Properties());
	public static final Item GARLIC_CRATE = block("garlic_crate", ModBlocks.GARLIC_CRATE, new Properties());
	public static final Item SWEET_POTATO_CRATE = block("sweet_potato_crate", ModBlocks.SWEET_POTATO_CRATE, new Properties());
	public static final Item TURNIP_CRATE = block("turnip_crate", ModBlocks.TURNIP_CRATE, new Properties());
	public static final Item ZUCCHINI_CRATE = block("zucchini_crate", ModBlocks.ZUCCHINI_CRATE, new Properties());
	public static final Item BEETROOT_BROWNIE_TRAY = block("beetroot_brownie_tray", ModBlocks.BEETROOT_BROWNIE_TRAY, new Properties());
	public static final Item STUFFED_BELLPEPPERS_BLOCK = block("stuffed_bellpeppers_block", ModBlocks.STUFFED_BELLPEPPERS_BLOCK, new Properties());
	public static final Item CARROT_CAKE = block("carrot_cake", ModBlocks.CARROT_CAKE, new Properties().stacksTo(1));
	public static final Item SWEET_POTATO_PIE = block("sweet_potato_pie", ModBlocks.SWEET_POTATO_PIE, new Properties());
	public static final Item ZUCCHINI_QUICHE = block("zucchini_quiche", ModBlocks.ZUCCHINI_QUICHE, new Properties());
	public static final Item VEGAN_PIZZA = block("vegan_pizza", ModBlocks.VEGAN_PIZZA, new Properties());
	public static final Item LASAGNA_PAN = block("lasagna_pan", ModBlocks.LASAGNA_PAN, new Properties());
	public static final Item MATURE_DANDELION = block("mature_dandelion", ModBlocks.MATURE_DANDELION, new Properties());
	public static final Item WILD_BELLPEPPERS = block("wild_bellpeppers", ModBlocks.WILD_BELLPEPPERS, new Properties());
	public static final Item WILD_BROCCOLI = block("wild_broccoli", ModBlocks.WILD_BROCCOLI, new Properties());
	public static final Item WILD_CAULIFLOWERS = block("wild_cauliflowers", ModBlocks.WILD_CAULIFLOWERS, new Properties());
	public static final Item WILD_GARLIC = block("wild_garlic", ModBlocks.WILD_GARLIC, new Properties());
	public static final Item WILD_SWEET_POTATOES = block("wild_sweet_potatoes", ModBlocks.WILD_SWEET_POTATOES, new Properties());
	public static final Item WILD_TURNIPS = block("wild_turnips", ModBlocks.WILD_TURNIPS, new Properties());
	public static final Item WILD_ZUCCHINIS = block("wild_zucchinis", ModBlocks.WILD_ZUCCHINIS, new Properties());
	public static final Item BELLPEPPER_SEEDS = nameBlock("bellpepper_seeds", ModBlocks.BELLPEPPER_CROP, new Properties());
	public static final Item BROCCOLI_SEEDS = nameBlock("broccoli_seeds", ModBlocks.BROCCOLI_CROP, new Properties());
	public static final Item CAULIFLOWER_SEEDS = nameBlock("cauliflower_seeds", ModBlocks.CAULIFLOWER_CROP, new Properties());
	public static final Item GARLIC_CLOVE = nameBlock("garlic_clove", ModBlocks.GARLIC_CROP, edible(food(1, 0.1F, false), Consumables.defaultFood().consumeSeconds(0.8F).build()));
	public static final Item SWEET_POTATO = nameBlock("sweet_potato", ModBlocks.SWEET_POTATO_CROP, edible(food(2, 0.4F, false), Consumables.defaultFood().build()));
	public static final Item TURNIP_SEEDS = nameBlock("turnip_seeds", ModBlocks.TURNIP_CROP, new Properties());
	public static final Item ZUCCHINI_SEEDS = nameBlock("zucchini_seeds", ModBlocks.ZUCCHINI_CROP, new Properties());
	public static final Item BELLPEPPER = item("bellpepper", Item::new, edible(food(2, 0.2F, false), Consumables.defaultFood().build()));
	public static final Item SMOKED_BELLPEPPER = item("smoked_bellpepper", Item::new, edible(food(4, 0.4F, false), Consumables.defaultFood().build()));
	public static final Item CACCIATORE = item("cacciatore", ConsumableItem::new, edible(food(14, 0.75F, false), Consumables.defaultFood()
				.onConsume(effect(ModEffects.NOURISHMENT, 6000, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item SHAKSHOUKA = item("shakshouka", ConsumableItem::new, edible(food(12, 0.8F, false), Consumables.defaultFood()
				.onConsume(effect(ModEffects.NOURISHMENT, 3600, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item STUFFED_BELLPEPPER = item("stuffed_bellpepper", Item::new, edible(food(8, 0.65F, false), Consumables.defaultFood()
				.onConsume(effect(ModEffects.NOURISHMENT, 6000, 1.0F)).build()));
	public static final Item UNCOOKED_MHADJEB = item("uncooked_mhadjeb", Item::new, edible(food(6, 0.4F, false), Consumables.defaultFood().build()));
	public static final Item MHADJEB = item("mhadjeb", Item::new, edible(food(12, 0.8F, false), Consumables.defaultFood().build()));
	public static final Item VEGAN_PIZZA_SLICE = item("vegan_pizza_slice", Item::new, edible(food(5, 0.5F, false), Consumables.defaultFood().build()));
	public static final Item CHICKEN_FAJITAS_WRAP = item("chicken_fajitas_wrap", Item::new, edible(food(10, 0.7F, false), Consumables.defaultFood().build()));
	public static final Item BROCCOLI = item("broccoli", Item::new, edible(food(2, 0.4F, false), Consumables.defaultFood().build()));
	public static final Item BROCCOLI_SALAD = item("broccoli_salad", ConsumableItem::new, edible(food(6, 0.6F, false), Consumables.defaultFood()
				.onConsume(effect(MobEffects.RESISTANCE, 100, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item BROCCOLI_SOUP = item("broccoli_soup", ConsumableItem::new, edible(food(10, 0.7F, false), Consumables.defaultFood()
				.onConsume(effect(ModEffects.NOURISHMENT, 600, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item PASTA_WITH_BROCCOLI = item("pasta_with_broccoli", ConsumableItem::new, edible(food(12, 0.8F, false), Consumables.defaultFood()
				.onConsume(effect(ModEffects.NOURISHMENT, 3600, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item STEAK_AND_BROCCOLI = item("steak_and_broccoli", ConsumableItem::new, edible(food(12, 0.8F, false), Consumables.defaultFood()
				.onConsume(effect(ModEffects.NOURISHMENT, 3600, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item CAULIFLOWER = item("cauliflower", Item::new, edible(food(4, 0.4F, false), Consumables.defaultFood().build()));
	public static final Item CAULIFLOWER_FLORET = item("cauliflower_floret", Item::new, edible(food(1, 0.1F, false), Consumables.defaultFood().consumeSeconds(0.8F).build()));
	public static final Item ROASTED_CAULIFLOWER_FLORET = item("roasted_cauliflower_floret", Item::new, edible(food(2, 0.3F, false), Consumables.defaultFood().consumeSeconds(0.8F).build()));
	public static final Item CAULIFLOWER_BREAD = item("cauliflower_bread", Item::new, edible(food(6, 0.6F, false), Consumables.defaultFood().build()));
	public static final Item CAULIFLOWER_SOUP = item("cauliflower_soup", ConsumableItem::new, edible(food(10, 0.7F, false), Consumables.defaultFood()
				.onConsume(effect(ModEffects.NOURISHMENT, 600, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item CAULIFLOWER_KUKU = item("cauliflower_kuku", ConsumableItem::new, edible(food(12, 0.8F, false), Consumables.defaultFood()
				.onConsume(effect(ModEffects.NOURISHMENT, 3600, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item GARLIC = item("garlic", Item::new, new Properties());
	public static final Item ROASTED_GARLIC_CLOVE = item("roasted_garlic_clove", Item::new, edible(food(2, 0.2F, false), Consumables.defaultFood().consumeSeconds(0.8F).build()));
	public static final Item GARLIC_BREAD = item("garlic_bread", Item::new, edible(food(5, 0.4F, false), Consumables.defaultFood().consumeSeconds(0.8F).build()));
	public static final Item GARLIC_CHICKEN_STEW = item("garlic_chicken_stew", ConsumableItem::new, edible(food(12, 0.8F, false), Consumables.defaultFood()
				.onConsume(effect(ModEffects.NOURISHMENT, 3600, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item GARLIC_BAKED_COD = item("garlic_baked_cod", ConsumableItem::new, edible(food(10, 0.6F, false), Consumables.defaultFood()
				.onConsume(effect(ModEffects.NOURISHMENT, 6000, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item GARLIC_RICE_WITH_CAULIFLOWER = item("garlic_rice_with_cauliflower", ConsumableItem::new, edible(food(14, 0.75F, false), Consumables.defaultFood()
				.onConsume(effect(ModEffects.NOURISHMENT, 6000, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item CESAR_SALAD = item("cesar_salad", ConsumableItem::new, edible(food(10, 0.7F, false), Consumables.defaultFood()
				.onConsume(effect(MobEffects.STRENGTH, 100, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item FERMENTED_GARLIC_HONEY = item("fermented_garlic_honey", ConsumableItem::new, edible(food(7, 0.7F, true), Consumables.defaultDrink()
				.onConsume(effect(MobEffects.REGENERATION, 100, 1.0F))
				.onConsume(effect(MobEffects.HEALTH_BOOST, 100, 1.0F)).build()).craftRemainder(Items.GLASS_BOTTLE).stacksTo(32));
	public static final Item GARLIC_STUFFED_MUSHROOMS = item("garlic_stuffed_mushrooms", Item::new, edible(food(7, 0.6F, false), Consumables.defaultFood().build()));
	public static final Item BAKED_SWEET_POTATO = item("baked_sweet_potato", Item::new, edible(food(4, 0.5F, false), Consumables.defaultFood().build()));
	public static final Item MASHED_POTATOES = item("mashed_potatoes", ConsumableItem::new, edible(food(10, 0.7F, false), Consumables.defaultFood()
				.onConsume(effect(ModEffects.NOURISHMENT, 600, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item POTATO_NOODLE = item("potato_noodle", Item::new, edible(food(4, 0.2F, false), Consumables.defaultFood().build()));
	public static final Item POTATO_NOODLES = item("potato_noodles", ConsumableItem::new, edible(food(12, 0.8F, false), Consumables.defaultFood()
				.onConsume(effect(MobEffects.RESISTANCE, 100, 1.0F))
				.onConsume(effect(ModEffects.NOURISHMENT, 3600, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item SWEET_POTATO_PIE_SLICE = item("sweet_potato_pie_slice", Item::new, edible(food(5, 0.3F, false), Consumables.defaultFood().build()));
	public static final Item SWEET_POTATO_DOUGH = item("sweet_potato_dough", Item::new, edible(food(3, 0.2F, false), Consumables.defaultFood()
				.onConsume(effect(MobEffects.HUNGER, 300, 0.3F)).build()));
	public static final Item SWEET_POTATO_CUPCAKE = item("sweet_potato_cupcake", Item::new, edible(food(6, 0.5F, false), Consumables.defaultFood()
				.onConsume(effect(MobEffects.SPEED, 100, 1.0F)).build()));
	public static final Item SWEET_POTATO_PANCAKES = item("sweet_potato_pancakes", ConsumableItem::new, edible(food(12, 0.8F, false), Consumables.defaultFood()
				.onConsume(effect(MobEffects.SPEED, 100, 1.0F))
				.onConsume(effect(ModEffects.NOURISHMENT, 3600, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item TURNIP = item("turnip", Item::new, edible(food(2, 0.4F, false), Consumables.defaultFood().build()));
	public static final Item TURNIP_BEEF_STEW = item("turnip_beef_stew", ConsumableItem::new, edible(food(14, 0.75F, false), Consumables.defaultFood()
				.onConsume(effect(ModEffects.NOURISHMENT, 6000, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item TURNIP_CAKE = item("turnip_cake", Item::new, edible(food(14, 0.75F, false), Consumables.defaultFood()
				.onConsume(effect(ModEffects.NOURISHMENT, 6000, 1.0F)).build()));
	public static final Item TURNIP_SALAD = item("turnip_salad", ConsumableItem::new, edible(food(6, 0.6F, false), Consumables.defaultFood()
				.onConsume(effect(MobEffects.HASTE, 100, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item TURNIP_WATER = item("turnip_water", ConsumableItem::new, edible(food(0, 0.0F, true), Consumables.defaultDrink()
				.onConsume(effect(MobEffects.RESISTANCE, 400, 1.0F)).build()).craftRemainder(Items.GLASS_BOTTLE).stacksTo(32));
	public static final Item TURNIP_MUTTON_SKEWER = item("turnip_mutton_skewer", ConsumableItem::new, edible(food(7, 0.7F, false), Consumables.defaultFood().build()).craftRemainder(Items.STICK));
	public static final Item COLESLAW = item("coleslaw", ConsumableItem::new, edible(food(8, 0.6F, false), Consumables.defaultFood()
				.onConsume(effect(ModEffects.NOURISHMENT, 3600, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item ZUCCHINI = item("zucchini", Item::new, edible(food(3, 0.4F, false), Consumables.defaultFood().build()));
	public static final Item ROASTED_ZUCCHINI = item("roasted_zucchini", Item::new, edible(food(4, 0.4F, false), Consumables.defaultFood().build()));
	public static final Item ZUCCHINI_SANDWICH = item("zucchini_sandwich", Item::new, edible(food(10, 0.7F, false), Consumables.defaultFood().build()));
	public static final Item ZUCCHINI_SLICE = item("zucchini_slice", Item::new, edible(food(2, 0.1F, false), Consumables.defaultFood().build()));
	public static final Item STUFFED_ZUCCHINIS = item("stuffed_zucchinis", ConsumableItem::new, edible(food(14, 0.75F, false), Consumables.defaultFood()
				.onConsume(effect(ModEffects.NOURISHMENT, 6000, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item ZUCCHINI_QUICHE_SLICE = item("zucchini_quiche_slice", Item::new, edible(food(6, 0.5F, false), Consumables.defaultFood().build()));
	public static final Item STUFFED_ZUCCHINI_BOAT = item("stuffed_zucchini_boat", Item::new, edible(food(10, 0.7F, false), Consumables.defaultFood().build()));
	public static final Item CARROT_JUICE = item("carrot_juice", ConsumableItem::new, edible(food(0, 0.0F, true), Consumables.defaultDrink()
				.onConsume(effect(MobEffects.NIGHT_VISION, 400, 1.0F)).build()).craftRemainder(Items.GLASS_BOTTLE).stacksTo(32));
	public static final Item DANDELION_JUICE = item("dandelion_juice", ConsumableItem::new, edible(food(0, 0.0F, true), Consumables.defaultDrink()
				.onConsume(effect(MobEffects.REGENERATION, 400, 1.0F)).build()).craftRemainder(Items.GLASS_BOTTLE).stacksTo(32));
	public static final Item DANDELION_LEAF = item("dandelion_leaf", Item::new, edible(food(1, 0.1F, false), Consumables.defaultFood().consumeSeconds(0.8F)
				.onConsume(effect(MobEffects.REGENERATION, 100, 1.0F)).build()));
	public static final Item DANDELION_AND_EGGS = item("dandelion_and_eggs", ConsumableItem::new, edible(food(10, 0.6F, false), Consumables.defaultFood()
				.onConsume(effect(MobEffects.REGENERATION, 100, 1.0F))
				.onConsume(effect(ModEffects.NOURISHMENT, 600, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item FISH_AND_CHIPS = item("fish_and_chips", ConsumableItem::new, edible(food(10, 0.6F, false), Consumables.defaultFood()
				.onConsume(effect(ModEffects.NOURISHMENT, 600, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item ROASTED_VEGETABLES = item("roasted_vegetables", ConsumableItem::new, edible(food(12, 0.8F, false), Consumables.defaultFood()
				.onConsume(effect(ModEffects.NOURISHMENT, 3600, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item BEETROOT_BROWNIE = item("beetroot_brownie", Item::new, edible(food(6, 0.5F, false), Consumables.defaultFood()
				.onConsume(effect(MobEffects.SPEED, 100, 1.0F)).build()));
	public static final Item CARROT_CAKE_SLICE = item("carrot_cake_slice", Item::new, edible(food(3, 0.2F, false), Consumables.defaultFood().build()));
	public static final Item LASAGNA_SLICE = item("lasagna_slice", ConsumableItem::new, edible(food(14, 0.75F, false), Consumables.defaultFood()
				.onConsume(effect(ModEffects.NOURISHMENT, 3600, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item RAW_VEGETARIAN_PATTY = item("raw_vegetarian_patty", Item::new, edible(food(3, 0.3F, false), Consumables.defaultFood().build()));
	public static final Item COOKED_VEGETARIAN_PATTY = item("cooked_vegetarian_patty", Item::new, edible(food(6, 0.8F, false), Consumables.defaultFood().build()));
	public static final Item VEGETARIAN_BURGER = item("vegetarian_burger", Item::new, edible(food(12, 0.8F, false), Consumables.defaultFood().build()));
	public static final Item RICE_AND_VEGETABLES = item("rice_and_vegetables", ConsumableItem::new, edible(food(14, 0.75F, false), Consumables.defaultFood()
				.onConsume(effect(ModEffects.NOURISHMENT, 6000, 1.0F)).build()).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item VEGETABLES_WRAP = item("vegetables_wrap", Item::new, edible(food(12, 0.8F, false), Consumables.defaultFood().build()));

	private ModItems() {
	}

	static void init() {
	}

	private static Item item(String name, Function<Properties, Item> factory, Properties properties) {
		Identifier id = VeggiesDelight.id(name);
		return Registry.register(BuiltInRegistries.ITEM, id,
				factory.apply(properties.setId(ResourceKey.create(Registries.ITEM, id))));
	}

	private static Item block(String name, Block block, Properties properties) {
		return item(name, p -> new BlockItem(block, p), properties.useBlockDescriptionPrefix());
	}

	/** Seeds and plantable vegetables, which are named after the item and not the crop block. */
	private static Item nameBlock(String name, Block block, Properties properties) {
		return item(name, p -> new BlockItem(block, p), properties);
	}

	private static FoodProperties food(int nutrition, float saturation, boolean alwaysEdible) {
		FoodProperties.Builder builder = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation);
		return alwaysEdible ? builder.alwaysEdible().build() : builder.build();
	}

	private static Properties edible(FoodProperties food, Consumable consumable) {
		return new Properties().food(food).component(DataComponents.CONSUMABLE, consumable);
	}

	private static ApplyStatusEffectsConsumeEffect effect(Holder<MobEffect> effect, int duration, float probability) {
		return new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(effect, duration, 0), probability);
	}
}
