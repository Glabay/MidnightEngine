package dev.midnightcoder.engine.input.keyboard;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.awt.Canvas;
import java.awt.event.KeyEvent;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Typed text reaches the game once, in the update after it was typed.
 *
 * @author Glabay | The Midnight Coder
 * @project MidnightRPG
 * @social Discord: Glabay
 * @website <a href="https://midnightcoder.dev">Midnight Coder</a>
 * @since 2026-12-11
 */
class AWTKeyboardInputManagerTest {
    private final Canvas source = new Canvas();

    @Test
    @DisplayName("typed characters arrive in order after the next update, then are gone")
    void typedText() {
        var keyboard = new AWTKeyboardInputManager();
        keyboard.keyTyped(typed('H'));
        keyboard.keyTyped(typed('i'));
        assertEquals("", keyboard.typedText(), "nothing until the update");
        keyboard.update();
        assertEquals("Hi", keyboard.typedText());
        keyboard.update();
        assertEquals("", keyboard.typedText());
    }

    @Test
    @DisplayName("Enter, Backspace and other control keys aren't typed text")
    void controlKeys() {
        var keyboard = new AWTKeyboardInputManager();
        keyboard.keyTyped(typed('\n'));
        keyboard.keyTyped(typed('\b'));
        keyboard.keyTyped(typed((char) 27));
        keyboard.keyTyped(typed('a'));
        keyboard.update();
        assertEquals("a", keyboard.typedText());
    }

    private KeyEvent typed(char c) {
        return new KeyEvent(source, KeyEvent.KEY_TYPED, 0, 0, KeyEvent.VK_UNDEFINED, c);
    }
}
