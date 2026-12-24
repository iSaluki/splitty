package alabaster.crabbersdelight;

import java.util.function.Function;

import alabaster.crabbersdelight.block.CrabTrapBlock;
import alabaster.crabbersdelight.block.FishPlaqueBlock;
import alabaster.crabbersdelight.block.LifePreserverBlock;
import alabaster.crabbersdelight.block.NautilusShellBlock;
import alabaster.crabbersdelight.block.NoteBlock;
import alabaster.crabbersdelight.block.SeashellBlock;
import alabaster.crabbersdelight.block.TackleBoxBlock;
import alabaster.crabbersdelight.block.WormBinBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.OffsetType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public final class ModBlocks {
	public static final Block CRAB_TRAP = register("crab_trap", CrabTrapBlock::new, planks().strength(2.0F, 3.0F).noLootTable());
	public static final Block FISH_PLAQUE = register("fish_plaque", FishPlaqueBlock::new, planks().noOcclusion());
	public static final Block NOTE_BLOCK = register("note_block", NoteBlock::new,
			planks().noOcclusion().strength(0.1F).noLootTable());
	public static final Block TACKLE_BOX = register("tackle_box", TackleBoxBlock::new,
			planks().noOcclusion().strength(2.5F).noLootTable());
	public static final Block SEASHELLS = register("seashells", SeashellBlock::new,
			Properties.ofFullCopy(Blocks.HORN_CORAL).offsetType(OffsetType.XZ));

	public static final Block CRAB_BARREL = crate("crab_barrel");
	public static final Block CLAM_BARREL = crate("clam_barrel");
	public static final Block CLAWSTER_BARREL = crate("clawster_barrel");
	public static final Block SHRIMP_BARREL = crate("shrimp_barrel");
	public static final Block COD_BARREL = crate("cod_barrel");
	public static final Block SALMON_BARREL = crate("salmon_barrel");
	public static final Block PUFFERFISH_BARREL = crate("pufferfish_barrel");
	public static final Block TROPICAL_FISH_BARREL = crate("tropical_fish_barrel");
	public static final Block SQUID_BARREL = crate("squid_barrel");
	public static final Block GLOW_SQUID_BARREL = crate("glow_squid_barrel");
	public static final Block FROG_LEG_BARREL = crate("frog_leg_barrel");
	public static final Block COCONUT_CRATE = crate("coconut_crate");
	public static final Block NAUTILUS_SHELL_BLOCK = register("nautilus_shell_block", NautilusShellBlock::new, shell());
	public static final Block PEARL_BLOCK = register("pearl_block", Block::new, shell());
	public static final Block SCUTE_BLOCK = register("scute_block", Block::new, shell());
	public static final Block SEA_PICKLE_CRATE = register("sea_pickle_crate", SlabBlock::new, planks().strength(2.0F, 3.0F));
	public static final Block WORM_BIN = register("worm_bin", WormBinBlock::new, planks().strength(2.0F));
	public static final Block WORMY_DIRT = register("wormy_dirt", Block::new, Properties.ofFullCopy(Blocks.DIRT));
	public static final Block LIFE_PRESERVER = register("life_preserver", LifePreserverBlock::new,
			Properties.ofFullCopy(Blocks.WOOL.white()).noOcclusion());

	private ModBlocks() {
	}

	static void init() {
	}

	private static Properties planks() {
		return Properties.ofFullCopy(Blocks.OAK_PLANKS).sound(SoundType.WOOD);
	}

	private static Properties shell() {
		return Properties.ofFullCopy(Blocks.PRISMARINE).strength(2.0F, 3.0F).sound(SoundType.CORAL_BLOCK);
	}

	private static Block crate(String name) {
		return register(name, Block::new, planks().strength(2.0F, 3.0F));
	}

	private static Block register(String name, Function<Properties, Block> factory, Properties properties) {
		Identifier id = CrabbersDelight.id(name);
		return Registry.register(BuiltInRegistries.BLOCK, id,
				factory.apply(properties.setId(ResourceKey.create(Registries.BLOCK, id))));
	}
}
