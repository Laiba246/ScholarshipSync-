package com.scholarshipsync.app;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

import com.scholarshipsync.core.view.common.MainFrame;
import com.scholarshipsync.core.view.common.Theme;
/** Application entry point. */
public final class Main {
    private Main() { }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                    | UnsupportedLookAndFeelException e) {
                System.err.println("Unable to set the cross-platform look and feel; using Swing's default.");
                e.printStackTrace(System.err);
            }
            Theme.install();
            ApplicationConfig config = new ApplicationConfig();
            new MainFrame(config).setVisible(true);
        });
    }
}
