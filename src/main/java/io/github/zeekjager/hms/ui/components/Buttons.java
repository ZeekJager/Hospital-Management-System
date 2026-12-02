package io.github.zeekjager.hms.ui.components;

import com.formdev.flatlaf.FlatClientProperties;
import io.github.zeekjager.hms.ui.Icons;
import io.github.zeekjager.hms.ui.Theme;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;

/** Factory for the secondary button styles. */
public final class Buttons {

    private Buttons() {
    }

    /** Outlined button with an optional icon. */
    public static JButton secondary(String text, String icon) {
        JButton b = new JButton(text);
        if (icon != null) {
            b.setIcon(Icons.text(icon, 16));
        }
        b.setFont(Theme.semibold(13f));
        b.setIconTextGap(8);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.putClientProperty(FlatClientProperties.STYLE, "margin: 8,14,8,14; focusWidth: 0; borderWidth: 1");
        return b;
    }

    /** Outlined button tinted with a colour (e.g. red for destructive actions). */
    public static JButton tinted(String text, String icon, Color color) {
        JButton b = secondary(text, null);
        b.setIcon(Icons.get(icon, 16, color));
        b.setForeground(color);
        return b;
    }

    /** Borderless icon-only button. */
    public static JButton icon(String icon, String tooltip) {
        JButton b = new JButton(Icons.text(icon, 18));
        b.setToolTipText(tooltip);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        b.putClientProperty(FlatClientProperties.STYLE, "margin: 8,8,8,8; arc: 12");
        return b;
    }
}
