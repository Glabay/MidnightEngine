package dev.midnightcoder.engine.input.keyboard;

/**
 * @author Glabay | Glabay-Studios
 * @project MidnightRPG
 * @social Discord: Glabay
 * @since 2026-04-30
 */
public interface KeyboardInputManager {
    boolean isKeyPressed(int keyCode);
    boolean isKeyReleased(int keyCode);
    boolean isKeyHeld(int keyCode);
    boolean noKeysHeld();

    /** @return the characters typed since the last update, in order, as the keyboard layout and Shift made them */
    default String typedText() {
        return "";
    }

    void update();
}
