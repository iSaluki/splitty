package alabaster.crabbersdelight;

import alabaster.crabbersdelight.block.CrabTrapMenu;
import alabaster.crabbersdelight.block.TackleBoxMenu;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public final class ModMenus {
	public static final MenuType<CrabTrapMenu> CRAB_TRAP = register("crab_trap", CrabTrapMenu::new);
	public static final MenuType<TackleBoxMenu> TACKLE_BOX = register("tackle_box", TackleBoxMenu::new);

	private ModMenus() {
	}

	static void init() {
	}

	private static <T extends AbstractContainerMenu> MenuType<T> register(String name, MenuType.MenuSupplier<T> factory) {
		return Registry.register(BuiltInRegistries.MENU, CrabbersDelight.id(name),
				new MenuType<>(factory, FeatureFlags.VANILLA_SET));
	}
}
