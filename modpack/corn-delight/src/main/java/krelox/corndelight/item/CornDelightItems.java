package krelox.corndelight.item;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import krelox.corndelight.CornDelight;
import krelox.corndelight.block.CornDelightBlocks;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.block.Block;
import vectorwing.farmersdelight.common.item.ConsumableItem;
import vectorwing.farmersdelight.common.registry.ModEffects;

public class CornDelightItems {
	/** Creative tab contents, in order. */
	public static final List<Item> ITEMS = new ArrayList<>();

	private static final Consumable FAST_FOOD = Consumables.defaultFood().consumeSeconds(0.8F).build();

	public static final Item CORN = food("corn", 2, 0.2F, Consumables.DEFAULT_FOOD, compostable(new Compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)));
	public static final Item CORN_SEEDS = register("corn_seeds", properties -> new BlockItem(CornDelightBlocks.CORN_CROP, properties),
			foodProperties(1, 0.2F, Consumables.DEFAULT_FOOD, compostable(new Compostable(ContextIntProviders.COMPOSTABLE_LOW))));
	public static final Item WILD_CORN = block(CornDelightBlocks.WILD_CORN, compostable(new Compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)));
	public static final Item CORN_CRATE = block(CornDelightBlocks.CORN_CRATE, new Properties());
	public static final Item CORN_KERNEL_BAG = block(CornDelightBlocks.CORN_KERNEL_BAG, new Properties());
	public static final Item GRILLED_CORN = food("grilled_corn", 6, 0.2F);
	public static final Item BOILED_CORN = food("boiled_corn", 6, 0.2F);
	public static final Item POPCORN = food("popcorn", 3, 0.5F, FAST_FOOD, new Properties());
	public static final Item CARAMEL_POPCORN = food("caramel_popcorn", 5, 0.6F, FAST_FOOD, new Properties());
	public static final Item POPCORN_BOX = block(CornDelightBlocks.POPCORN_BOX, new Properties());
	public static final Item CREAMED_CORN = meal("creamed_corn", 7, 0.5F, new MobEffectInstance(ModEffects.COMFORT, 3600));
	public static final Item CORN_SOUP = meal("corn_soup", 10, 0.9F, new MobEffectInstance(ModEffects.COMFORT, 3600));
	public static final Item CREAMY_CORN_DRINK = register("creamy_corn_drink", properties -> new ConsumableItem(properties, true),
			new Properties()
					.food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.6F).alwaysEdible().build())
					.component(DataComponents.CONSUMABLE, withEffects(Consumables.defaultDrink(),
							new MobEffectInstance(ModEffects.COMFORT, 1200), new MobEffectInstance(MobEffects.REGENERATION, 1200)))
					.stacksTo(16)
					.craftRemainder(Items.GLASS_BOTTLE));
	public static final Item CORNBREAD_BATTER = food("cornbread_batter", 1, 0.2F);
	public static final Item CORNBREAD = food("cornbread", 4, 0.5F);
	public static final Item CORN_DOG = food("corn_dog", 8, 0.9F);
	public static final Item CLASSIC_CORN_DOG = food("classic_corn_dog", 10, 0.9F);
	public static final Item RAW_TORTILLA = food("raw_tortilla", 1, 0.2F);
	public static final Item TORTILLA = food("tortilla", 3, 0.4F);
	public static final Item TORTILLA_CHIP = food("tortilla_chip", 1, 0.1F, FAST_FOOD, new Properties());
	public static final Item TACO = register("taco", properties -> new ConsumableItem(properties, true),
			foodProperties(12, 0.8F, withEffects(Consumables.defaultFood(), new MobEffectInstance(MobEffects.STRENGTH, 600)), new Properties()));
	public static final Item CORNBREAD_STUFFING = meal("cornbread_stuffing", 12, 1.0F, new MobEffectInstance(ModEffects.NOURISHMENT, 6000));
	public static final Item NACHOS_BLOCK = block(CornDelightBlocks.NACHOS_BLOCK, new Properties().stacksTo(1));
	public static final Item NACHOS_BOWL = meal("nachos_bowl", 12, 1.0F, new MobEffectInstance(ModEffects.NOURISHMENT, 6000));

	private static Item food(String name, int nutrition, float saturation) {
		return food(name, nutrition, saturation, Consumables.DEFAULT_FOOD, new Properties());
	}

	private static Item food(String name, int nutrition, float saturation, Consumable consumable, Properties properties) {
		return register(name, Item::new, foodProperties(nutrition, saturation, consumable, properties));
	}

	private static Item meal(String name, int nutrition, float saturation, MobEffectInstance effect) {
		return register(name, properties -> new ConsumableItem(properties, true),
				foodProperties(nutrition, saturation, withEffects(Consumables.defaultFood(), effect), new Properties())
						.stacksTo(16)
						.craftRemainder(Items.BOWL));
	}

	private static Properties foodProperties(int nutrition, float saturation, Consumable consumable, Properties properties) {
		return properties
				.food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build())
				.component(DataComponents.CONSUMABLE, consumable);
	}

	private static Properties compostable(Compostable compostable) {
		return new Properties().component(DataComponents.COMPOSTABLE, compostable);
	}

	private static Consumable withEffects(Consumable.Builder builder, MobEffectInstance... effects) {
		return builder.onConsume(new ApplyStatusEffectsConsumeEffect(List.of(effects))).build();
	}

	private static Item block(Block block, Properties properties) {
		return register(BuiltInRegistries.BLOCK.getKey(block).getPath(), p -> new BlockItem(block, p), properties.useBlockDescriptionPrefix());
	}

	private static Item register(String name, Function<Properties, Item> factory, Properties properties) {
		Identifier id = CornDelight.id(name);
		Item item = Registry.register(BuiltInRegistries.ITEM, id, factory.apply(properties.setId(ResourceKey.create(Registries.ITEM, id))));
		ITEMS.add(item);
		return item;
	}

	public static void registerItems() {
	}
}
