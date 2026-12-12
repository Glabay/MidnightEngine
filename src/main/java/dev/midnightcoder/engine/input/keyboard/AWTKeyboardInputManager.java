package dev.midnightcoder.engine.input.keyboard;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * @author Glabay | Glabay-Studios
 * @project MidnightRPG
 * @social Discord: Glabay
 * @since 2026-04-30
 */
public class AWTKeyboardInputManager implements KeyboardInputManager, KeyListener {

    private final Set<Integer> currentKeys = new HashSet<>();
    private final Set<Integer> previousKeys = new HashSet<>();
    /** Filled on the AWT thread, emptied on the game thread. */
    private final Queue<Character> typing = new ConcurrentLinkedQueue<>();
    private String typed = "";

    @Override
    public boolean isKeyPressed(int keyCode) {
        return currentKeys.contains(keyCode) &&
            !previousKeys.contains(keyCode);
    }

    @Override
    public boolean isKeyReleased(int keyCode) {
        return !previousKeys.contains(keyCode) &&
            currentKeys.contains(keyCode);
    }

    @Override
    public boolean isKeyHeld(int keyCode) {
        return currentKeys.contains(keyCode);
    }

    @Override
    public boolean noKeysHeld() {
        return currentKeys.isEmpty();
    }

    @Override
    public String typedText() {
        return typed;
    }

    @Override
    public void update() {
        previousKeys.clear();
        previousKeys.addAll(currentKeys);
        var text = new StringBuilder();
        for (Character c; (c = typing.poll()) != null; ) {
            text.append(c);
        }
        typed = text.toString();
    }

    @Override
    public void keyTyped(KeyEvent e) {
        var c = e.getKeyChar();
        // Enter, Backspace and the like arrive here too; they are read as key presses instead.
        if (c != KeyEvent.CHAR_UNDEFINED && !Character.isISOControl(c)) {
            typing.add(c);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        currentKeys.add(e.getKeyCode());
    }

    @Override
    public void keyReleased(KeyEvent e) {
        currentKeys.remove(e.getKeyCode());
    }
}
