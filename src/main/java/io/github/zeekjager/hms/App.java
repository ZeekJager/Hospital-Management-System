package io.github.zeekjager.hms;

import io.github.zeekjager.hms.ui.LoginFrame;
import io.github.zeekjager.hms.ui.Theme;

import javax.swing.SwingUtilities;

/** Entry point: applies the theme and opens the sign-in window. */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            new LoginFrame().setVisible(true);
        });
    }
}
