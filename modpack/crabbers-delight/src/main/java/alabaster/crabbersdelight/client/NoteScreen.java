package alabaster.crabbersdelight.client;

import java.util.Optional;

import alabaster.crabbersdelight.CrabbersDelight;
import alabaster.crabbersdelight.ModComponents;
import alabaster.crabbersdelight.item.NoteNetworking;
import alabaster.crabbersdelight.item.NoteScreens;
import com.mojang.datafixers.util.Either;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringUtil;
import net.minecraft.world.InteractionHand;

/** The paper that the note screens are written on. */
abstract class NoteScreen extends Screen {
	private static final Identifier BACKGROUND = CrabbersDelight.id("textures/gui/note.png");
	private static final int IMAGE_SIZE = 192;
	private static final int TOP = 2;
	private static final int TEXT_WIDTH = 114;
	private static final int TEXT_TOP = TOP + 30;
	private static final int LINE_HEIGHT = 9;
	private static final int BUTTON_Y = TOP + IMAGE_SIZE + 2;
	private static final int BLACK = 0xFF000000;

	private NoteScreen(Component title) {
		super(title);
	}

	int textLeft() {
		return (width - IMAGE_SIZE) / 2 + 36;
	}

	void addButton(Button.Builder button, int x, int width) {
		addRenderableWidget(button.bounds(this.width / 2 + x, BUTTON_Y, width, 20).build());
	}

	void centered(GuiGraphicsExtractor graphics, Component text, int y) {
		graphics.text(font, text, textLeft() + (TEXT_WIDTH - font.width(text)) / 2, y, BLACK, false);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean isInGameUi() {
		return true;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, (width - IMAGE_SIZE) / 2, TOP, 0.0F, 0.0F, IMAGE_SIZE, IMAGE_SIZE, 256, 256);
	}

	static class Opener extends NoteScreens {
		@Override
		public void read(ModComponents.SignedNote note) {
			Minecraft.getInstance().gui.setScreen(new Read(note));
		}

		@Override
		public void edit(BlockPos pos, String text) {
			Minecraft.getInstance().gui.setScreen(new Edit(Either.right(pos), text));
		}

		@Override
		public void edit(InteractionHand hand, String text) {
			Minecraft.getInstance().gui.setScreen(new Edit(Either.left(hand), text));
		}
	}

	private static class Read extends NoteScreen {
		private final ModComponents.SignedNote note;

		private Read(ModComponents.SignedNote note) {
			super(Component.translatable("gui.crabbersdelight.note.read"));
			this.note = note;
		}

		@Override
		protected void init() {
			addButton(Button.builder(CommonComponents.GUI_DONE, button -> onClose()), -100, 200);
		}

		@Override
		public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
			super.extractRenderState(graphics, mouseX, mouseY, partialTick);
			if (!note.title().isBlank()) {
				centered(graphics, Component.literal(note.title()), 18);
			}
			graphics.textWithWordWrap(font, Component.literal(note.text()), textLeft(), TEXT_TOP, TEXT_WIDTH, BLACK, false);
			if (!note.author().isBlank()) {
				graphics.text(font, "- " + note.author(), textLeft(),
						TEXT_TOP + font.split(Component.literal(note.text()), TEXT_WIDTH).size() * LINE_HEIGHT + 6, BLACK, false);
			}
		}
	}

	private static class Edit extends NoteScreen {
		private final Either<InteractionHand, BlockPos> target;
		private final boolean signing;
		private String text;
		private String name;

		private Edit(Either<InteractionHand, BlockPos> target, String text) {
			this(target, text, "", false);
		}

		private Edit(Either<InteractionHand, BlockPos> target, String text, String name, boolean signing) {
			super(Component.translatable("gui.crabbersdelight.note.edit"));
			this.target = target;
			this.text = text;
			this.name = name;
			this.signing = signing;
		}

		@Override
		protected void init() {
			if (signing) {
				Button sign = Button.builder(Component.translatable("book.finalizeButton"), button -> save(Optional.of(name.trim())))
						.bounds(width / 2 + 2, BUTTON_Y, 98, 20).build();
				EditBox box = new EditBox(font, textLeft() - 3, 50, TEXT_WIDTH, LINE_HEIGHT + 2, Component.translatable("book.sign.titlebox"));
				box.setMaxLength(ModComponents.MAX_TITLE_LENGTH);
				box.setBordered(false);
				box.setCentered(true);
				box.setTextColor(BLACK);
				box.setTextShadow(false);
				box.setResponder(value -> {
					name = value;
					sign.active = !StringUtil.isBlank(value);
				});
				box.setValue(name);
				sign.active = !StringUtil.isBlank(name);
				addRenderableWidget(box);
				addButton(Button.builder(CommonComponents.GUI_CANCEL, button -> setSigning(false)), -100, 98);
				addRenderableWidget(sign);
				setInitialFocus(box);
			} else {
				MultiLineEditBox box = MultiLineEditBox.builder().setShowDecorations(false).setTextColor(BLACK).setCursorColor(BLACK)
						.setShowBackground(false).setTextShadow(false).setX(textLeft() - 4).setY(TEXT_TOP - 4)
						.build(font, TEXT_WIDTH + 8, 134, title);
				box.setCharacterLimit(ModComponents.MAX_NOTE_LENGTH);
				box.setLineLimit(14);
				box.setValue(text, true);
				box.setValueListener(value -> text = value);
				addRenderableWidget(box);
				addButton(Button.builder(CommonComponents.GUI_DONE, button -> save(Optional.empty())), -100, 98);
				addButton(Button.builder(Component.translatable("gui.crabbersdelight.note.sign"), button -> setSigning(true)), 2, 98);
				setInitialFocus(box);
			}
		}

		/** A new screen, as the clicked button would take the focus from a rebuilt one. */
		private void setSigning(boolean signing) {
			minecraft.gui.setScreen(new Edit(target, text, name, signing));
		}

		private void save(Optional<String> title) {
			ClientPlayNetworking.send(new NoteNetworking.WriteNote(target, text, title));
			onClose();
		}

		@Override
		public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
			super.extractRenderState(graphics, mouseX, mouseY, partialTick);
			if (signing) {
				centered(graphics, Component.translatable("gui.crabbersdelight.note.editTitle"), 34);
				centered(graphics, Component.translatable("book.byAuthor", minecraft.player.getName()), 62);
				graphics.textWithWordWrap(font, Component.translatable("gui.crabbersdelight.note.finalizeWarning"), textLeft(), 82,
						TEXT_WIDTH, BLACK, false);
			}
		}
	}
}
