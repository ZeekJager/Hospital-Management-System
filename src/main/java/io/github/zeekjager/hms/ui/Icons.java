package io.github.zeekjager.hms.ui;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.extras.FlatSVGUtils;

import java.awt.Color;
import java.awt.Image;
import java.util.List;
import java.util.function.Supplier;

/** Line icons (from resources/icons) tinted at paint time so they follow the theme. */
public final class Icons {

    private Icons() {
    }

    public static FlatSVGIcon get(String name, int size, Color color) {
        return get(name, size, () -> color);
    }

    public static FlatSVGIcon get(String name, int size, Supplier<Color> color) {
        FlatSVGIcon icon = new FlatSVGIcon("icons/" + name + ".svg", size, size);
        icon.setColorFilter(new FlatSVGIcon.ColorFilter(c -> color.get()));
        return icon;
    }

    /** Icon in the current text colour. */
    public static FlatSVGIcon text(String name, int size) {
        return get(name, size, Theme::text);
    }

    public static FlatSVGIcon muted(String name, int size) {
        return get(name, size, Theme::muted);
    }

    public static List<Image> appImages() {
        return FlatSVGUtils.createWindowIconImages("/icons/app.svg");
    }

    public static FlatSVGIcon app(int size) {
        return new FlatSVGIcon("icons/app.svg", size, size);
    }
}
