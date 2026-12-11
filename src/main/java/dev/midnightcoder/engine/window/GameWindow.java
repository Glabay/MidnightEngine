package dev.midnightcoder.engine.window;

import dev.midnightcoder.engine.input.keyboard.AWTKeyboardInputManager;
import dev.midnightcoder.engine.input.mouse.AWTMouseInputHandler;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * @author Glabay | Glabay-Studios
 * @project MidnightEngine
 * @social Discord: Glabay
 * @since 2026-04-30
 */
public class GameWindow extends Canvas {
    private Runnable onClose = () -> System.exit(0);

    public GameWindow(String title, int width, int height, AWTKeyboardInputManager inputManager, AWTMouseInputHandler mouseManager) {
        setPreferredSize(new Dimension(width, height));
        setIgnoreRepaint(true);
        setFocusable(true);
        requestFocus();

        var frame = new JFrame(title);
            frame.setResizable(false);
            frame.add(this);
            frame.pack();
            // The game decides how to close, so it can save first; see setOnClose.
            frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent event) {
                    onClose.run();
                }
            });
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

        createBufferStrategy(3);

        addKeyListener(inputManager);
        addMouseListener(mouseManager);
        addMouseMotionListener(mouseManager);
        addMouseWheelListener(mouseManager);
    }

    /**
     * @param onClose what to do when the player closes the window; by default the program exits at once
     */
    public void setOnClose(Runnable onClose) {
        this.onClose = onClose;
    }

    public Canvas getCanvas() {
        return this;
    }
}
