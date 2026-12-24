package alabaster.crabbersdelight.item;

import alabaster.crabbersdelight.ModComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;

/** How common code opens the note screens. */
public class NoteScreens {
	/** Replaced by the client. */
	public static NoteScreens opener = new NoteScreens();

	public void read(ModComponents.SignedNote note) {
	}

	public void edit(BlockPos pos, String text) {
	}

	public void edit(InteractionHand hand, String text) {
	}
}
