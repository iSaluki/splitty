package cn.foggyhillside.ends_delight;

import java.util.function.Function;

import cn.foggyhillside.ends_delight.item.ChorusFlowerTeaItem;
import cn.foggyhillside.ends_delight.item.ChorusItem;
import cn.foggyhillside.ends_delight.item.EndermanGristleItem;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.level.block.Block;
import vectorwing.farmersdelight.common.FoodValues;
import vectorwing.farmersdelight.common.item.ConsumableItem;
import vectorwing.farmersdelight.common.item.KnifeItem;
import vectorwing.farmersdelight.common.item.component.consumable.ExtinguishConsumeEffect;
import vectorwing.farmersdelight.common.item.component.consumable.RemoveRandomStatusEffectsConsumeEffect;
import vectorwing.farmersdelight.common.registry.ModEffects;
import vectorwing.farmersdelight.refabricated.FDRefabricatedTags;

public final class ModItems {
	private static final ToolMaterial DRAGON_EGG_SHELL = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 1250, 6.0F, 2.5F, 14, repairedWith("dragon_egg_shell"));
	private static final ToolMaterial END_STONE = new ToolMaterial(BlockTags.INCORRECT_FOR_STONE_TOOL, 200, 4.0F, 1.0F, 5, repairedWith("end_stone"));
	private static final ToolMaterial PURPUR = new ToolMaterial(BlockTags.INCORRECT_FOR_STONE_TOOL, 200, 4.0F, 1.0F, 5, repairedWith("purpur"));
	private static final ToolMaterial DRAGON_TOOTH_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1561, 8.0F, 3.5F, 10, repairedWith("dragon_tooth"));

	public static final Item CHORUS_FRUIT_CRATE = block("chorus_fruit_crate", ModBlocks.CHORUS_FRUIT_CRATE, new Properties());
	public static final Item END_STOVE = block("end_stove", ModBlocks.END_STOVE, new Properties());
	public static final Item DRAGON_EGG_SHELL_KNIFE = item("dragon_egg_shell_knife", KnifeItem::new, knife(DRAGON_EGG_SHELL));
	public static final Item PURPUR_KNIFE = item("purpur_knife", KnifeItem::new, knife(PURPUR));
	public static final Item END_STONE_KNIFE = item("end_stone_knife", KnifeItem::new, knife(END_STONE));
	public static final Item DRAGON_TOOTH_KNIFE = item("dragon_tooth_knife", KnifeItem::new, knife(DRAGON_TOOTH_MATERIAL));
	public static final Item ENDER_PEARL_GRAIN = item("ender_pearl_grain", Item::new, new Properties());
	public static final Item CHORUS_FRUIT_GRAIN = item("chorus_fruit_grain", Item::new, snack(1, 0.6F, false));
	public static final Item CHORUS_SUCCULENT = block("chorus_succulent", ModBlocks.CHORUS_SUCCULENT, snack(2, 0.8F, false));
	public static final Item DRIED_CHORUS_FLOWER = item("dried_chorus_flower", Item::new, new Properties());
	public static final Item DRAGON_TOOTH = item("dragon_tooth", Item::new, new Properties());
	public static final Item NON_HATCHABLE_DRAGON_EGG = item("non_hatchable_dragon_egg", Item::new, new Properties().rarity(Rarity.RARE));
	public static final Item HALF_DRAGON_EGG_SHELL = item("half_dragon_egg_shell", Item::new, new Properties().rarity(Rarity.UNCOMMON));
	public static final Item LIQUID_DRAGON_EGG = item("liquid_dragon_egg", ConsumableItem::new,
			food(14, 0.5F, true,
					effect(MobEffects.REGENERATION, 1200, 0),
					effect(MobEffects.STRENGTH, 1200, 0),
					effect(MobEffects.RESISTANCE, 1200, 0),
					effect(MobEffects.BLINDNESS, 400, 0)));
	public static final Item FRIED_DRAGON_EGG = item("fried_dragon_egg", ConsumableItem::new,
			food(20, 0.5F, true,
					effect(MobEffects.REGENERATION, 4800, 2),
					effect(MobEffects.STRENGTH, 4800, 2),
					effect(MobEffects.RESISTANCE, 4800, 2)));
	public static final Item SHULKER_MEAT = item("shulker_meat", ConsumableItem::new,
			food(4, 0.5F, true,
					effect(MobEffects.LEVITATION, 80, 1)));
	public static final Item SHULKER_MEAT_SLICE = item("shulker_meat_slice", ConsumableItem::new,
			snack(2, 0.6F, true,
					effect(MobEffects.LEVITATION, 40, 1)));
	public static final Item ROASTED_SHULKER_MEAT = item("roasted_shulker_meat", ConsumableItem::new,
			food(6, 0.5F, true,
					effect(MobEffects.LEVITATION, 80, 1)));
	public static final Item ROASTED_SHULKER_MEAT_SLICE = item("roasted_shulker_meat_slice", ConsumableItem::new,
			snack(3, 0.8F, true,
					effect(MobEffects.LEVITATION, 40, 1)));
	public static final Item DRAGON_LEG = item("dragon_leg", Item::new, food(8, 0.6F, false));
	public static final Item SMOKED_DRAGON_LEG = item("smoked_dragon_leg", ConsumableItem::new,
			food(15, 0.6F, false,
					effect(MobEffects.REGENERATION, 300, 1)));
	public static final Item RAW_DRAGON_MEAT = item("raw_dragon_meat", Item::new, food(8, 0.6F, false));
	public static final Item ROASTED_DRAGON_MEAT = item("roasted_dragon_meat", ConsumableItem::new,
			food(15, 0.6F, false,
					effect(MobEffects.REGENERATION, 300, 1)));
	public static final Item RAW_DRAGON_MEAT_CUTS = item("raw_dragon_meat_cuts", Item::new, snack(3, 0.6F, false));
	public static final Item ROASTED_DRAGON_MEAT_CUTS = item("roasted_dragon_meat_cuts", ConsumableItem::new,
			snack(6, 0.6F, false,
					effect(MobEffects.REGENERATION, 100, 1)));
	public static final Item RAW_ENDERMITE_MEAT = item("raw_ender_mite_meat", Item::new, food(3, 0.6F, false));
	public static final Item DRIED_ENDERMITE_MEAT = item("dried_endermite_meat", Item::new, food(5, 0.6F, false));
	public static final Item ENDERMAN_GRISTLE = item("enderman_gristle", p -> new EndermanGristleItem(p, 0.3F, false, false), snack(2, 0.8F, true));
	public static final Item CHORUS_SAUCE = item("chorus_sauce", p -> new ConsumableItem(p, false, false), food(3, 0.5F, false).craftRemainder(Items.BOWL));
	public static final Item SHULKER_OMELETTE_MIXTURE = item("shulker_omelette_mixture", ConsumableItem::new,
			food(5, 0.5F, true,
					effect(MobEffects.LEVITATION, 100, 1)));
	public static final Item SHULKER_OMELETTE = item("shulker_omelette", ConsumableItem::new,
			food(11, 0.6F, true,
					effect(MobEffects.LEVITATION, 100, 1),
					effect(MobEffects.REGENERATION, 100, 0)));
	public static final Item RAW_ENDER_SAUSAGE = item("raw_ender_sausage", p -> new EndermanGristleItem(p, 0.3F, false, false), food(6, 0.6F, true));
	public static final Item ENDER_SAUSAGE = item("ender_sausage", p -> new EndermanGristleItem(p, 0.2F, true, true),
			food(9, 0.6F, true,
					effect(MobEffects.REGENERATION, 160, 1)));
	public static final Item ENDER_BAMBOO_RICE = item("ender_bamboo_rice", ConsumableItem::new,
			food(15, 0.6F, false,
					effect(MobEffects.REGENERATION, 300, 1),
					effect(ModEffects.NOURISHMENT, 3600, 0)));
	public static final Item STUFFED_RICE_CAKE = item("stuffed_rice_cake", p -> new ChorusItem(p, false, false, true), food(6, 0.7F, true));
	public static final Item CHORUS_FLOWER_PIE = item("chorus_flower_pie", p -> new ChorusItem(p, true, false, true),
			food(4, 0.6F, false,
					effect(MobEffects.REGENERATION, 100, 0)));
	public static final Item CHORUS_COOKIE = item("chorus_cookie", p -> new ChorusItem(p, false, false, true), food(2, 0.6F, false));
	public static final Item CHORUS_FRUIT_POPSICLE = item("chorus_fruit_popsicle", p -> new ChorusItem(p, false, false, false), food(3, 0.2F, true, new ExtinguishConsumeEffect()).stacksTo(16));
	public static final Item CHORUS_FRUIT_WINE = item("chorus_fruit_wine", p -> new ChorusItem(p, false, true, false), drink(0, 0.0F, true,
					new RemoveRandomStatusEffectsConsumeEffect(FDRefabricatedTags.MobEffects.HOT_COCOA_IGNORED, true)).craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
	public static final Item CHORUS_FRUIT_MILK_TEA = item("chorus_fruit_milk_tea", p -> new ChorusItem(p, false, false, true), drink(6, 0.5F, true).craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
	public static final Item BUBBLE_TEA = item("bubble_tea", p -> new ChorusItem(p, false, false, true), drink(8, 0.5F, true).craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
	public static final Item DRAGON_BREATH_SODA = item("dragon_breath_soda", ConsumableItem::new,
			drink(0, 0.0F, true,
					effect(MobEffects.STRENGTH, 1200, 1),
					effect(MobEffects.RESISTANCE, 1200, 0)).craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
	public static final Item CHORUS_FLOWER_TEA = item("chorus_flower_tea", ChorusFlowerTeaItem::new,
			drink(0, 0.0F, true,
					effect(MobEffects.REGENERATION, 100, 1),
					effect(MobEffects.RESISTANCE, 400, 0)).craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
	public static final Item CHORUS_FRUIT_PIE = block("chorus_fruit_pie", ModBlocks.CHORUS_FRUIT_PIE, new Properties());
	public static final Item CHORUS_FRUIT_PIE_SLICE = item("chorus_fruit_pie_slice", p -> new ChorusItem(p, true, false, true),
			new Properties().food(FoodValues.PIE_SLICE).component(DataComponents.CONSUMABLE, FoodValues.ConsumableValues.PIE_SLICE));
	public static final Item ENDER_CONGEE = item("ender_congee", ConsumableItem::new,
			food(10, 0.6F, true,
					effect(MobEffects.REGENERATION, 300, 1),
					effect(MobEffects.RESISTANCE, 900, 1),
					effect(MobEffects.HEALTH_BOOST, 900, 2),
					effect(ModEffects.COMFORT, 3600, 0)).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item DRAGON_BREATH_AND_CHORUS_SOUP = item("dragon_breath_and_chorus_soup", p -> new ChorusItem(p, true, true, false),
			drink(16, 0.6F, true,
					effect(MobEffects.REGENERATION, 400, 1),
					effect(MobEffects.STRENGTH, 1200, 1),
					effect(MobEffects.RESISTANCE, 1200, 0),
					effect(ModEffects.COMFORT, 3600, 0)).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item SHULKER_SOUP = item("shulker_soup", ConsumableItem::new,
			food(8, 0.6F, true,
					effect(MobEffects.LEVITATION, 100, 1),
					effect(ModEffects.COMFORT, 3600, 0)).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item ENDER_NOODLE = item("ender_noodle", ConsumableItem::new,
			food(8, 0.6F, true,
					effect(MobEffects.LEVITATION, 50, 1),
					effect(ModEffects.COMFORT, 3600, 0)).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item ENDERMAN_GRISTLE_STEW = item("enderman_gristle_stew", p -> new EndermanGristleItem(p, 0.2F, true, true),
			food(7, 0.7F, true,
					effect(ModEffects.NOURISHMENT, 3600, 0)).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item STIR_FRIED_SHULKER_MEAT = item("stir_fried_shulker_meat", ConsumableItem::new,
			food(10, 0.8F, true,
					effect(MobEffects.LEVITATION, 100, 1),
					effect(ModEffects.NOURISHMENT, 3600, 0)).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item ROASTED_DRAGON_STEAK = item("roasted_dragon_steak", ConsumableItem::new,
			food(18, 0.5F, true,
					effect(MobEffects.REGENERATION, 500, 1),
					effect(ModEffects.NOURISHMENT, 6000, 0)).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item END_MIXED_SALAD = item("end_mixed_salad", ConsumableItem::new,
			food(10, 0.6F, false,
					effect(MobEffects.REGENERATION, 120, 0),
					effect(MobEffects.SPEED, 200, 0)).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item ASSORTED_SALAD = item("assorted_salad", ConsumableItem::new,
			food(14, 0.5F, false,
					effect(MobEffects.REGENERATION, 200, 0),
					effect(MobEffects.SPEED, 500, 0),
					effect(MobEffects.STRENGTH, 500, 0)).craftRemainder(Items.SHULKER_SHELL).stacksTo(16));
	public static final Item END_BARBECUE_STICK = item("end_barbecue_stick", ConsumableItem::new,
			food(10, 0.7F, true,
					effect(MobEffects.REGENERATION, 100, 1)));
	public static final Item DRAGON_LEG_BLOCK = block("dragon_leg_with_sauce_block", ModBlocks.DRAGON_LEG_BLOCK, new Properties().stacksTo(1));
	public static final Item DRAGON_LEG_WITH_SAUCE = item("dragon_leg_with_sauce", ConsumableItem::new,
			food(10, 0.7F, false,
					effect(MobEffects.ABSORPTION, 1500, 2),
					effect(MobEffects.REGENERATION, 300, 1),
					effect(ModEffects.NOURISHMENT, 6000, 0)).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item STEAMED_DRAGON_EGG_BLOCK = block("steamed_dragon_egg_block", ModBlocks.STEAMED_DRAGON_EGG_BLOCK, new Properties().stacksTo(1));
	public static final Item STEAMED_DRAGON_EGG = item("steamed_dragon_egg", ConsumableItem::new,
			food(12, 0.6F, false,
					effect(MobEffects.ABSORPTION, 1200, 2),
					effect(ModEffects.NOURISHMENT, 6000, 0),
					effect(MobEffects.REGENERATION, 1200, 2),
					effect(MobEffects.STRENGTH, 1200, 2),
					effect(MobEffects.RESISTANCE, 1200, 2)).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item DRAGON_MEAT_STEW_BLOCK = block("dragon_meat_stew_block", ModBlocks.DRAGON_MEAT_STEW_BLOCK, new Properties().stacksTo(1));
	public static final Item DRAGON_MEAT_STEW = item("dragon_meat_stew", ConsumableItem::new,
			food(10, 0.6F, false,
					effect(MobEffects.ABSORPTION, 1500, 2),
					effect(MobEffects.REGENERATION, 300, 1),
					effect(MobEffects.STRENGTH, 600, 1),
					effect(ModEffects.NOURISHMENT, 6000, 0)).craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item GRILLED_SHULKER_BLOCK = block("grilled_shulker_block", ModBlocks.GRILLED_SHULKER_BLOCK, new Properties().stacksTo(1));
	public static final Item GRILLED_SHULKER = item("grilled_shulker", ConsumableItem::new,
			food(8, 0.6F, false,
					effect(MobEffects.REGENERATION, 100, 0),
					effect(MobEffects.LEVITATION, 40, 1),
					effect(ModEffects.NOURISHMENT, 6000, 0)).craftRemainder(Items.BOWL).stacksTo(16));

	private ModItems() {
	}

	static void init() {
	}

	private static Item item(String name, Function<Properties, Item> factory, Properties properties) {
		Identifier id = EndsDelight.id(name);
		return Registry.register(BuiltInRegistries.ITEM, id,
				factory.apply(properties.setId(ResourceKey.create(Registries.ITEM, id))));
	}

	private static Item block(String name, Block block, Properties properties) {
		return item(name, p -> new BlockItem(block, p), properties.useBlockDescriptionPrefix());
	}

	private static Properties knife(ToolMaterial material) {
		return vectorwing.farmersdelight.common.registry.ModItems.knifeItem(material);
	}

	private static TagKey<Item> repairedWith(String material) {
		return TagKey.create(Registries.ITEM, EndsDelight.id(material + "_tool_materials"));
	}

	private static Properties food(int nutrition, float saturation, boolean alwaysEdible, ConsumeEffect... effects) {
		return edible(Consumables.defaultFood(), nutrition, saturation, alwaysEdible, effects);
	}

	private static Properties snack(int nutrition, float saturation, boolean alwaysEdible, ConsumeEffect... effects) {
		return edible(Consumables.defaultFood().consumeSeconds(0.8F), nutrition, saturation, alwaysEdible, effects);
	}

	private static Properties drink(int nutrition, float saturation, boolean alwaysEdible, ConsumeEffect... effects) {
		return edible(Consumables.defaultDrink(), nutrition, saturation, alwaysEdible, effects);
	}

	private static Properties edible(Consumable.Builder consumable, int nutrition, float saturation, boolean alwaysEdible,
			ConsumeEffect... effects) {
		FoodProperties.Builder food = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation);
		if (alwaysEdible) {
			food.alwaysEdible();
		}
		for (ConsumeEffect effect : effects) {
			consumable.onConsume(effect);
		}
		return new Properties().food(food.build()).component(DataComponents.CONSUMABLE, consumable.build());
	}

	private static ConsumeEffect effect(Holder<MobEffect> effect, int duration, int amplifier) {
		return new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(effect, duration, amplifier));
	}
}
