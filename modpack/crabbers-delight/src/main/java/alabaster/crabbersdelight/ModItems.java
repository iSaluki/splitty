package alabaster.crabbersdelight;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import alabaster.crabbersdelight.item.BottledNoteItem;
import alabaster.crabbersdelight.item.ConchItem;
import alabaster.crabbersdelight.item.ContainerBlockItem;
import alabaster.crabbersdelight.item.CrabClawItem;
import alabaster.crabbersdelight.item.EquipmentItems;
import alabaster.crabbersdelight.item.LureItem;
import alabaster.crabbersdelight.item.MessageBottleItem;
import alabaster.crabbersdelight.item.NoteItem;
import alabaster.crabbersdelight.item.TooltipItem;
import alabaster.crabbersdelight.item.WormItem;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;
import vectorwing.farmersdelight.common.FoodValues;
import vectorwing.farmersdelight.common.item.ConsumableItem;

public final class ModItems {
	/** In the order of the creative tab. */
	public static final List<Item> ALL = new ArrayList<>();

	public static final Item CRAB_SPAWN_EGG = register("crab_spawn_egg", SpawnEggItem::new,
			new Properties().spawnEgg(ModEntities.CRAB));
	public static final Item CRAB_BUCKET = register("crab_bucket",
			props -> new MobBucketItem(ModEntities.CRAB, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, props),
			new Properties().stacksTo(1));

	public static final Item CLAM = simple("clam");
	public static final Item PEARL = register("pearl", Item::new, new Properties().trimMaterial(
			ResourceKey.create(Registries.TRIM_MATERIAL, CrabbersDelight.id("pearl"))));
	public static final Item CAN = simple("can");
	public static final Item CORAL_FRAGMENTS = simple("coral_fragments");
	public static final Item FISH_BONES = simple("fish_bones");

	public static final Item BUCKET_OF_CRAB_CHUM = chum("bucket_of_crab_chum");
	public static final Item BUCKET_OF_CLAWSTER_CHUM = chum("bucket_of_clawster_chum");
	public static final Item BUCKET_OF_CLAM_CHUM = chum("bucket_of_clam_chum");
	public static final Item BUCKET_OF_SHRIMP_CHUM = chum("bucket_of_shrimp_chum");
	public static final Item CRAB_CLAW = register("crab_claw", CrabClawItem::new,
			new Properties().durability(128).component(DataComponents.TOOL, ShearsItem.createToolProperties()));
	public static final Item PEARL_NECKLACE = register("pearl_necklace", EquipmentItems.PearlNecklace::new,
			new Properties().durability(128).enchantable(25).repairable(PEARL).component(DataComponents.EQUIPPABLE,
					Equippable.builder(EquipmentSlot.CHEST).setEquipSound(SoundEvents.ARMOR_EQUIP_GENERIC)
							.setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID, CrabbersDelight.id("pearl_necklace"))).build()));
	public static final Item COCONUT_HELMET = register("coconut_helmet", EquipmentItems.CoconutHelmet::new,
			new Properties().durability(64).attributes(ItemAttributeModifiers.builder().add(Attributes.ARMOR,
							new AttributeModifier(CrabbersDelight.id("coconut_helmet_armor"), 3.0, AttributeModifier.Operation.ADD_VALUE),
							EquipmentSlotGroup.HEAD).build())
					.component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD)
							.setEquipSound(SoundEvents.ARMOR_EQUIP_TURTLE).build()));
	public static final Item LIFE_PRESERVER = register("life_preserver",
			props -> new TooltipItem.OfBlock(ModBlocks.LIFE_PRESERVER, props, "tooltip.crabbersdelight.life_preserver.desc"),
			new Properties().useBlockDescriptionPrefix().component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.LEGS)
					.setEquipSound(SoundEvents.ARMOR_EQUIP_GENERIC).setDamageOnHurt(false).build()));
	public static final Item CONCH = register("conch", ConchItem::new, new Properties().stacksTo(1));

	public static final Item CRAB_TRAP = register("crab_trap", ContainerBlockItem.CrabTrap::new,
			new Properties().useBlockDescriptionPrefix());
	public static final Item FISH_PLAQUE = block(ModBlocks.FISH_PLAQUE);
	public static final Item TACKLE_BOX = register("tackle_box", ContainerBlockItem.TackleBox::new,
			new Properties().useBlockDescriptionPrefix().stacksTo(1));
	public static final Item BARBED_LURE = lure("barbed_lure", LureItem.Effect.BARBED);
	public static final Item DOUBLE_LURE = lure("double_lure", LureItem.Effect.DOUBLE);
	public static final Item MAGNETIC_LURE = lure("magnetic_lure", LureItem.Effect.MAGNETIC);
	public static final Item AUTOMATIC_LURE = lure("automatic_lure", LureItem.Effect.AUTOMATIC);
	public static final Item STORM_LURE = lure("storm_lure", LureItem.Effect.STORM);
	public static final Item FISHING_LINE = register("fishing_line",
			props -> new TooltipItem(props, "tooltip.crabbersdelight.fishing_line.desc"), new Properties().durability(64));
	public static final Item WORM = register("worm", WormItem::new, new Properties());
	public static final Item WORMY_DIRT = block(ModBlocks.WORMY_DIRT);
	public static final Item WORM_BIN = block(ModBlocks.WORM_BIN);

	// The coconut itself is the one of Fish of Thieves.
	public static final Item COCONUT_HALVE = food("coconut_halve", 2, 0.4F);
	public static final Item COCONUT_MILK = register("coconut_milk", props -> new ConsumableItem(props, false, true),
			drink(new FoodProperties.Builder().nutrition(1).saturationModifier(0.5F).alwaysEdible().build(),
					FoodValues.ConsumableValues.MILK_BOTTLE));
	public static final Item COCONUT_PUDDING = food("coconut_pudding", 6, 0.5F, Items.GLASS_BOTTLE);

	public static final Item SEASHELLS = block(ModBlocks.SEASHELLS);

	public static final Item RAW_CRAB = food("crab", 2, 0.3F);
	public static final Item COOKED_CRAB = food("cooked_crab", 4, 0.8F);
	public static final Item RAW_CLAWSTER = food("clawster", 3, 0.5F);
	public static final Item COOKED_CLAWSTER = food("cooked_clawster", 7, 0.8F);
	public static final Item RAW_SHRIMP = effectFood("shrimp", 1, 0.3F, true, MobEffects.HUNGER, 600, 0.3F);
	public static final Item COOKED_SHRIMP = snack("cooked_shrimp", 3, 0.6F);
	public static final Item RAW_CLAM_MEAT = snack("raw_clam_meat", 2, 0.3F);
	public static final Item COOKED_CLAM_MEAT = snack("cooked_clam_meat", 4, 0.8F);
	public static final Item RAW_SQUID_TENTACLES = food("raw_squid_tentacles", 3, 0.5F);
	public static final Item RAW_GLOW_SQUID_TENTACLES = food("raw_glow_squid_tentacles", 3, 0.5F);
	public static final Item COOKED_SQUID_TENTACLES = food("cooked_squid_tentacles", 7, 0.8F);
	public static final Item COOKED_GLOW_SQUID_TENTACLES = food("cooked_glow_squid_tentacles", 7, 0.8F);
	public static final Item RAW_FROG_LEG = food("raw_frog_leg", 2, 0.3F);
	public static final Item COOKED_FROG_LEG = food("cooked_frog_leg", 4, 0.7F);
	public static final Item FRIED_FISH = food("fried_fish", 5, 0.6F);
	public static final Item FISH_SANDWICH = food("fish_sandwich", 10, 0.8F);

	public static final Item CRAB_CAKES = nourishing("crab_cakes", 10, 0.6F, 1200, null);
	public static final Item CRAB_LEGS = food("crab_legs", 3, 0.6F);
	public static final Item FISH_STICK = food("fish_stick", 5, 0.6F);
	public static final Item SURF_AND_TURF = nourishing("surf_and_turf", 14, 0.8F, 6000, null);
	public static final Item SHRIMP_SKEWER = food("shrimp_skewer", 8, 0.8F);
	public static final Item CLAM_BAKE = nourishing("clam_bake", 13, 0.9F, 6000, null);
	public static final Item COOKED_TROPICAL_FISH = snack("cooked_tropical_fish", 3, 0.8F);
	public static final Item PUFFERFISH_SLICE = effectFood("pufferfish_slice", 1, 0.1F, true, MobEffects.POISON, 300, 0.3F);
	public static final Item COOKED_PUFFERFISH_SLICE = snack("cooked_pufferfish_slice", 3, 0.5F);
	public static final Item TROPICAL_FISH_SLICE = snack("tropical_fish_slice", 1, 0.1F);
	public static final Item COOKED_TROPICAL_FISH_SLICE = snack("cooked_tropical_fish_slice", 3, 0.5F);
	public static final Item STUFFED_NAUTILUS_SHELL = nourishing("stuffed_nautilus_shell", 8, 0.7F, 3600, Items.NAUTILUS_SHELL);
	public static final Item SQUID_KEBAB = food("squid_kebab", 8, 0.8F);
	public static final Item FROG_LEG_KEBAB = food("frog_leg_kebab", 9, 0.8F);
	public static final Item JAR_OF_PICKLES = food("jar_of_pickles", 4, 0.4F, Items.GLASS_BOTTLE);

	public static final Item KELP_SHAKE = register("kelp_shake", ConsumableItem::new,
			drink(new FoodProperties.Builder().alwaysEdible().build(), Consumables.defaultDrink()
					.onConsume(effect(MobEffects.DOLPHINS_GRACE, 300, 1.0F)).build()));
	public static final Item SEA_PICKLE_JUICE = register("sea_pickle_juice", ConsumableItem::new,
			drink(foodProperties(2, 0.2F), Consumables.defaultDrink().onConsume(effect(MobEffects.NAUSEA, 600, 1.0F))
					.onConsume(effect(MobEffects.WATER_BREATHING, 3600, 1.0F)).build()));

	public static final Item BISQUE = nourishing("bisque", 8, 0.75F, 3600, Items.BOWL);
	public static final Item SEAFOOD_GUMBO = nourishing("seafood_gumbo", 12, 0.9F, 3600, Items.BOWL);
	public static final Item CLAM_CHOWDER = nourishing("clam_chowder", 7, 0.6F, 3600, Items.BOWL);
	public static final Item SHRIMP_FRIED_RICE = nourishing("shrimp_fried_rice", 7, 0.7F, 600, Items.BOWL);
	public static final Item CORAL_CRUNCH = register("coral_crunch", ConsumableItem::new,
			new Properties().food(foodProperties(4, 0.2F), Consumables.defaultFood().consumeSeconds(0.8F)
					.onConsume(new ApplyStatusEffectsConsumeEffect(FoodValues.nourishment(1200))).build())
					.craftRemainder(Items.BOWL).stacksTo(16));
	public static final Item TURTLE_STEW = register("turtle_stew", ConsumableItem::new,
			new Properties().food(foodProperties(7, 0.6F), Consumables.defaultFood().consumeSeconds(0.8F)
					.onConsume(effect(MobEffects.RESISTANCE, 1200, 1.0F)).build()).craftRemainder(Items.TURTLE_SCUTE));

	public static final Item CRAB_BARREL = block(ModBlocks.CRAB_BARREL);
	public static final Item CLAM_BARREL = block(ModBlocks.CLAM_BARREL);
	public static final Item CLAWSTER_BARREL = block(ModBlocks.CLAWSTER_BARREL);
	public static final Item SHRIMP_BARREL = block(ModBlocks.SHRIMP_BARREL);
	public static final Item COD_BARREL = block(ModBlocks.COD_BARREL);
	public static final Item SALMON_BARREL = block(ModBlocks.SALMON_BARREL);
	public static final Item PUFFERFISH_BARREL = block(ModBlocks.PUFFERFISH_BARREL);
	public static final Item TROPICAL_FISH_BARREL = block(ModBlocks.TROPICAL_FISH_BARREL);
	public static final Item SQUID_BARREL = block(ModBlocks.SQUID_BARREL);
	public static final Item GLOW_SQUID_BARREL = block(ModBlocks.GLOW_SQUID_BARREL);
	public static final Item FROG_LEG_BARREL = block(ModBlocks.FROG_LEG_BARREL);
	public static final Item COCONUT_CRATE = block(ModBlocks.COCONUT_CRATE);
	public static final Item NAUTILUS_SHELL_BLOCK = block(ModBlocks.NAUTILUS_SHELL_BLOCK);
	public static final Item PEARL_BLOCK = block(ModBlocks.PEARL_BLOCK);
	public static final Item SCUTE_BLOCK = block(ModBlocks.SCUTE_BLOCK);
	public static final Item SEA_PICKLE_CRATE = block(ModBlocks.SEA_PICKLE_CRATE);

	public static final Item NOTE = register("note", NoteItem::new, new Properties().stacksTo(16));
	public static final Item SIGNED_NOTE = register("signed_note", NoteItem.Signed::new, new Properties().stacksTo(16));
	public static final Item MESSAGE_BOTTLE = register("message_bottle", MessageBottleItem::new, new Properties());
	public static final Item BOTTLED_NOTE = register("bottled_note", BottledNoteItem::new, new Properties().stacksTo(16));

	private ModItems() {
	}

	static void init() {
	}

	private static Item simple(String name) {
		return register(name, Item::new, new Properties());
	}

	private static Item chum(String name) {
		return register(name, Item::new, new Properties().durability(48));
	}

	private static Item lure(String name, LureItem.Effect effect) {
		return register(name, props -> new LureItem(props, effect, "tooltip.crabbersdelight." + name + ".desc"),
				new Properties().durability(64));
	}

	private static Item block(Block block) {
		return register(BuiltInRegistries.BLOCK.getKey(block).getPath(), props -> new BlockItem(block, props),
				new Properties().useBlockDescriptionPrefix());
	}

	private static FoodProperties foodProperties(int nutrition, float saturation) {
		return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
	}

	private static ApplyStatusEffectsConsumeEffect effect(Holder<MobEffect> effect, int duration, float chance) {
		return new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(effect, duration, 0), chance);
	}

	private static Item food(String name, int nutrition, float saturation) {
		return plainFood(name, new Properties().food(foodProperties(nutrition, saturation)));
	}

	private static Item food(String name, int nutrition, float saturation, Item remainder) {
		return plainFood(name, new Properties().food(foodProperties(nutrition, saturation)).craftRemainder(remainder));
	}

	private static Item snack(String name, int nutrition, float saturation) {
		return plainFood(name, new Properties().food(foodProperties(nutrition, saturation), FoodValues.ConsumableValues.FAST_FOOD));
	}

	private static Item plainFood(String name, Properties properties) {
		return register(name, props -> new ConsumableItem(props, false), properties);
	}

	private static Item effectFood(String name, int nutrition, float saturation, boolean fast, Holder<MobEffect> effect,
			int duration, float chance) {
		return register(name, ConsumableItem::new, new Properties().food(foodProperties(nutrition, saturation),
				Consumables.defaultFood().consumeSeconds(fast ? 0.8F : 1.6F).onConsume(effect(effect, duration, chance)).build()));
	}

	private static Item nourishing(String name, int nutrition, float saturation, int duration, @Nullable Item remainder) {
		Properties properties = new Properties().food(foodProperties(nutrition, saturation), Consumables.defaultFood()
				.onConsume(new ApplyStatusEffectsConsumeEffect(FoodValues.nourishment(duration))).build());
		if (remainder != null) {
			properties.craftRemainder(remainder);
		}
		if (remainder == Items.BOWL) {
			properties.stacksTo(16);
		}
		return register(name, ConsumableItem::new, properties);
	}

	private static Properties drink(FoodProperties food, Consumable consumable) {
		return new Properties().food(food, consumable).craftRemainder(Items.GLASS_BOTTLE).stacksTo(16);
	}

	private static Item register(String name, Function<Properties, Item> factory, Properties properties) {
		Identifier id = CrabbersDelight.id(name);
		Item item = Registry.register(BuiltInRegistries.ITEM, id,
				factory.apply(properties.setId(ResourceKey.create(Registries.ITEM, id))));
		ALL.add(item);
		return item;
	}
}
