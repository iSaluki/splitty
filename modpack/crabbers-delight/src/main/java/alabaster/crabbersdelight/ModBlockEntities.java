package alabaster.crabbersdelight;

import java.util.Set;

import alabaster.crabbersdelight.block.CrabTrapBlockEntity;
import alabaster.crabbersdelight.block.FishPlaqueBlockEntity;
import alabaster.crabbersdelight.block.NoteBlockEntity;
import alabaster.crabbersdelight.block.TackleBoxBlockEntity;
import alabaster.crabbersdelight.block.WormBinBlockEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
	public static final BlockEntityType<CrabTrapBlockEntity> CRAB_TRAP =
			register("crab_trap", CrabTrapBlockEntity::new, ModBlocks.CRAB_TRAP);
	public static final BlockEntityType<FishPlaqueBlockEntity> FISH_PLAQUE =
			register("fish_plaque", FishPlaqueBlockEntity::new, ModBlocks.FISH_PLAQUE);
	public static final BlockEntityType<NoteBlockEntity> NOTE = register("note", NoteBlockEntity::new, ModBlocks.NOTE_BLOCK);
	public static final BlockEntityType<TackleBoxBlockEntity> TACKLE_BOX =
			register("tackle_box", TackleBoxBlockEntity::new, ModBlocks.TACKLE_BOX);
	public static final BlockEntityType<WormBinBlockEntity> WORM_BIN =
			register("worm_bin", WormBinBlockEntity::new, ModBlocks.WORM_BIN);

	private ModBlockEntities() {
	}

	static void init() {
	}

	private static <T extends BlockEntity> BlockEntityType<T> register(String name,
			BlockEntityType.BlockEntitySupplier<T> factory, Block block) {
		return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, CrabbersDelight.id(name),
				new BlockEntityType<>(factory, Set.of(block)));
	}
}
