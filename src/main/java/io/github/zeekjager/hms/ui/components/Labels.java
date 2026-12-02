package io.github.zeekjager.hms.ui.components;

import io.github.zeekjager.hms.ui.Theme;

import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Font;
import java.util.function.Supplier;

/** Labels whose colour is looked up at paint time, so they follow light/dark switches. */
public final class Labels {

    private Labels() {
    }

    public static JLabel title(String text, float size) {
        return themed(text, Theme.bold(size), Theme::text);
    }

    public static JLabel heading(String text) {
        return themed(text, Theme.semibold(15.5f), Theme::text);
    }

    public static JLabel body(String text) {
        return themed(text, Theme.regular(13f), Theme::text);
    }

    public static JLabel strong(String text, float size) {
        return themed(text, Theme.semibold(size), Theme::text);
    }

    public static JLabel muted(String text) {
        return muted(text, 12.5f);
    }

    public static JLabel muted(String text, float size) {
        return themed(text, Theme.regular(size), Theme::muted);
    }

    public static JLabel field(String text) {
        return themed(text, Theme.semibold(12.5f), Theme::text);
    }

    public static JLabel themed(String text, Font font, Supplier<Color> color) {
        JLabel label = new JLabel(text) {
            @Override
            public Color getForeground() {
                return color == null ? super.getForeground() : color.get();
            }
        };
        label.setFont(font);
        return label;
    }
}
