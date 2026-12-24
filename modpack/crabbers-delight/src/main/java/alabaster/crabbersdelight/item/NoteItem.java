package alabaster.crabbersdelight.item;

import java.util.function.Consumer;

import alabaster.crabbersdelight.ModBlocks;
import alabaster.crabbersdelight.ModComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Is stuck to a wall or floor, or opened when used anywhere else. */
public class NoteItem extends BlockItem {
	public NoteItem(Properties properties) {
		super(ModBlocks.NOTE_BLOCK, properties);
	}

	/** Falls through to {@link #use} where the note can't be attached. */
	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		return context.getClickedFace() != Direction.DOWN && level.getBlockState(pos).isCollisionShapeFullBlock(level, pos)
				? super.useOn(context) : InteractionResult.PASS;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level.isClientSide()) {
			open(player.getItemInHand(hand), hand);
		}
		return InteractionResult.SUCCESS;
	}

	void open(ItemStack stack, InteractionHand hand) {
		NoteScreens.opener.edit(hand, stack.getOrDefault(ModComponents.NOTE, ModComponents.Note.EMPTY).text());
	}

	public static class Signed extends NoteItem {
		private static final String[] GENERATIONS = {"original", "copy", "copy_of_copy", "tattered"};

		public Signed(Properties properties) {
			super(properties);
		}

		@Override
		void open(ItemStack stack, InteractionHand hand) {
			ModComponents.SignedNote note = stack.get(ModComponents.SIGNED_NOTE);
			if (note != null) {
				NoteScreens.opener.read(note);
			}
		}

		@Override
		public Component getName(ItemStack stack) {
			ModComponents.SignedNote note = stack.get(ModComponents.SIGNED_NOTE);
			return note != null && !note.title().isBlank() ? Component.literal(note.title()) : super.getName(stack);
		}

		@Override
		public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip,
				TooltipFlag flag) {
			ModComponents.SignedNote note = stack.get(ModComponents.SIGNED_NOTE);
			if (note != null) {
				tooltip.accept(TooltipItem.line("item.crabbersdelight.signed_note.author", note.author()));
				if (note.generation() >= 0 && note.generation() < GENERATIONS.length) {
					tooltip.accept(TooltipItem.line("gui.crabbersdelight.note.generation." + GENERATIONS[note.generation()]));
				}
			}
		}
	}
}
