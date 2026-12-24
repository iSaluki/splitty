package alabaster.crabbersdelight;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ModTags {
	public static final TagKey<Item> CRAB_TRAP_BAIT = item("crab_trap_bait");
	public static final TagKey<Item> CRAB_TEMPT_ITEM = item("crab_tempt_item");
	public static final TagKey<Item> CHUMS = item("creature_chums");
	public static final TagKey<Item> FISHING_BAIT = item("fishing_bait");
	public static final TagKey<Item> FISHING_LURE = item("fishing_lure");
	public static final TagKey<Item> FISHING_LINE = item("fishing_line");
	public static final TagKey<Block> CRAB_SPAWN_ON = TagKey.create(Registries.BLOCK, CrabbersDelight.id("crab_spawn_on"));

	private ModTags() {
	}

	private static TagKey<Item> item(String name) {
		return TagKey.create(Registries.ITEM, CrabbersDelight.id(name));
	}
}
