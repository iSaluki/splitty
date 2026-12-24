package io.github.isaluki.splitty.packcompat.controller;

import dev.isxander.controlify.api.gui.keyboard.InputTarget;
import me.shedaniel.rei.impl.client.gui.widget.basewidgets.TextFieldWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.sdl.SDLKeyboard;

/** Types into an REI text field from Controlify's on-screen keyboard. */
record TextFieldTarget(TextFieldWidget field) implements InputTarget {
	@Override
	public boolean supportsCharInput() {
		return true;
	}

	@Override
	public boolean acceptChar(char ch, int modifiers) {
		field.setFocused(true);
		return field.charTyped(new CharacterEvent(ch));
	}

	@Override
	public boolean supportsKeyCodeInput() {
		return true;
	}

	@Override
	public boolean acceptKeyCode(int key, int scancode, int modifiers) {
		field.setFocused(true);
		return field.keyPressed(new KeyEvent(key, SDLKeyboard.SDL_GetKeyFromScancode(key, (short) 0, false), modifiers));
	}

	@Override
	public boolean supportsCursorMovement() {
		return true;
	}

	@Override
	public boolean moveCursor(int amount) {
		field.moveCursorTo(Math.clamp(field.getCursor() + amount, 0, field.getText().length()));
		return true;
	}

	@Override
	public boolean supportsCopying() {
		return true;
	}

	@Override
	public boolean copy() {
		Minecraft.getInstance().keyboardHandler.setClipboard(field.getText());
		return true;
	}
}
