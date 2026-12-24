package cn.foggyhillside.ends_delight;

import java.util.List;
import java.util.function.Supplier;

import vectorwing.farmersdelight.refabricated.mlconfigs.ConfigBuilder;
import vectorwing.farmersdelight.refabricated.mlconfigs.ConfigType;

public final class ModConfig {
	public static final Supplier<List<String>> END_MOBS;
	public static final Supplier<Boolean> GRISTLE_TELEPORT;
	public static final Supplier<Integer> TELEPORT_RANGE_SIZE;
	public static final Supplier<Integer> TELEPORT_MAX_HEIGHT;

	static {
		ConfigBuilder builder = ConfigBuilder.create(EndsDelight.MOD_ID, ConfigType.COMMON);
		builder.push("Configs for End's Delight");
		END_MOBS = builder.comment("Mobs that take more damage from the Dragon Tooth Knife")
				.define("allowedMobs", List.of("minecraft:enderman", "minecraft:endermite", "minecraft:ender_dragon",
						"minecraft:shulker"));
		GRISTLE_TELEPORT = builder.comment("Teleport upwards after eating Enderman Gristle and food made from it (default: true)")
				.define("enableGristleTeleport", true);
		TELEPORT_RANGE_SIZE = builder.comment("Height range of the gristle teleport (default: 24)")
				.define("teleportRangeSize", 24, 1, 32);
		TELEPORT_MAX_HEIGHT = builder.comment("Maximum height of the gristle teleport (default: 32)")
				.define("teleportMaxHeight", 32, 1, 64);
		builder.pop();
		builder.build().forceLoad();
	}

	private ModConfig() {
	}

	static void init() {
	}
}
