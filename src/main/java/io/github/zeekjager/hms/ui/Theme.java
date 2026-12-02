package io.github.zeekjager.hms.ui;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.fonts.inter.FlatInterFont;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;

import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;
import java.util.HashMap;
import java.util.Map;
import java.util.prefs.Preferences;

/** Colours, fonts and the FlatLaf setup for light and dark mode. */
public final class Theme {

    public static final Color PRIMARY = new Color(0x0D9488);
    public static final Color PRIMARY_BRIGHT = new Color(0x14B8A6);
    public static final Color INDIGO = new Color(0x6366F1);
    public static final Color SKY = new Color(0x0EA5E9);
    public static final Color VIOLET = new Color(0x8B5CF6);
    public static final Color PINK = new Color(0xEC4899);
    public static final Color SUCCESS = new Color(0x10B981);
    public static final Color WARNING = new Color(0xF59E0B);
    public static final Color DANGER = new Color(0xEF4444);
    public static final Color INFO = new Color(0x3B82F6);

    /** Colours used for avatars and chart series. */
    public static final Color[] PALETTE = {PRIMARY_BRIGHT, INDIGO, SKY, VIOLET, PINK, WARNING, SUCCESS, INFO};

    private static final Preferences PREFS = Preferences.userNodeForPackage(Theme.class);
    private static boolean dark;
    private static boolean fontsInstalled;

    private Theme() {
    }

    public static void install() {
        install(PREFS.getBoolean("dark", false));
    }

    public static void install(boolean darkMode) {
        dark = darkMode;
        PREFS.putBoolean("dark", darkMode);
        if (!fontsInstalled) {
            FlatInterFont.install();
            FlatInterFont.installSemiBold();
            fontsInstalled = true;
        }
        FlatLaf.setPreferredFontFamily(FlatInterFont.FAMILY);

        Map<String, String> vars = new HashMap<>();
        vars.put("@accentColor", "#0D9488");
        vars.put("@background", hex(card()));
        vars.put("@foreground", hex(text()));
        FlatLaf.setGlobalExtraDefaults(vars);
        if (dark) {
            FlatMacDarkLaf.setup();
        } else {
            FlatMacLightLaf.setup();
        }

        UIManager.put("defaultFont", new Font(FlatInterFont.FAMILY, Font.PLAIN, 13));
        UIManager.put("Component.arc", 12);
        UIManager.put("Button.arc", 12);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("Component.focusWidth", 2);
        UIManager.put("Component.innerFocusWidth", 0);
        UIManager.put("Component.borderColor", ui(border()));
        UIManager.put("TextField.margin", new Insets(8, 10, 8, 10));
        UIManager.put("PasswordField.margin", new Insets(8, 10, 8, 10));
        UIManager.put("ComboBox.padding", new Insets(6, 10, 6, 10));
        UIManager.put("ComboBox.buttonStyle", "button");
        UIManager.put("ComboBox.buttonBackground", ui(card()));
        UIManager.put("ComboBox.buttonEditableBackground", ui(card()));
        UIManager.put("ComboBox.buttonArrowColor", ui(muted()));
        UIManager.put("ComboBox.buttonSeparatorColor", ui(card()));
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.track", ui(new Color(0, 0, 0, 0)));
        UIManager.put("Table.rowHeight", 56);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.intercellSpacing", new java.awt.Dimension(0, 1));
        UIManager.put("Table.gridColor", ui(border()));
        UIManager.put("Table.background", ui(card()));
        UIManager.put("Table.selectionBackground", ui(blend(card(), PRIMARY, dark ? 0.28f : 0.11f)));
        UIManager.put("Table.selectionForeground", ui(text()));
        UIManager.put("Table.selectionInactiveBackground", ui(blend(card(), PRIMARY, dark ? 0.2f : 0.08f)));
        UIManager.put("Table.selectionInactiveForeground", ui(text()));
        UIManager.put("TableHeader.height", 42);
        UIManager.put("TableHeader.background", ui(card()));
        UIManager.put("TableHeader.bottomSeparatorColor", ui(border()));
        UIManager.put("TableHeader.separatorColor", ui(card()));
        UIManager.put("TableHeader.foreground", ui(muted()));
        UIManager.put("TitlePane.unifiedBackground", true);
        UIManager.put("OptionPane.buttonAreaBorder", javax.swing.BorderFactory.createEmptyBorder(12, 0, 0, 0));
        UIManager.put("ToolTip.background", ui(dark ? new Color(0x1E293B) : new Color(0x0F172A)));
        UIManager.put("ToolTip.foreground", Color.WHITE);
    }

    public static boolean isDark() {
        return dark;
    }

    /** Page background behind the cards. */
    public static Color background() {
        return dark ? new Color(0x0B1220) : new Color(0xF3F6FB);
    }

    public static Color card() {
        return dark ? new Color(0x111A2E) : Color.WHITE;
    }

    public static Color border() {
        return dark ? new Color(0x1F2A44) : new Color(0xE5EAF2);
    }

    public static Color text() {
        return dark ? new Color(0xE2E8F0) : new Color(0x0F172A);
    }

    public static Color muted() {
        return dark ? new Color(0x94A3B8) : new Color(0x64748B);
    }

    /** Hover and track colour. */
    public static Color subtle() {
        return dark ? new Color(0x18233B) : new Color(0xF1F5F9);
    }

    public static Color sidebar() {
        return dark ? new Color(0x070C17) : new Color(0x0B1324);
    }

    public static Color alpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }

    /** Mixes {@code amount} of {@code over} into {@code base}, giving an opaque colour. */
    public static Color blend(Color base, Color over, float amount) {
        return new Color(
                Math.round(base.getRed() + (over.getRed() - base.getRed()) * amount),
                Math.round(base.getGreen() + (over.getGreen() - base.getGreen()) * amount),
                Math.round(base.getBlue() + (over.getBlue() - base.getBlue()) * amount));
    }

    public static Color colorFor(String key) {
        int hash = key == null ? 0 : Math.abs(key.hashCode());
        return PALETTE[hash % PALETTE.length];
    }

    public static Font regular(float size) {
        return new Font(FlatInterFont.FAMILY, Font.PLAIN, 1).deriveFont(size);
    }

    public static Font semibold(float size) {
        return new Font(FlatInterFont.FAMILY_SEMIBOLD, Font.PLAIN, 1).deriveFont(size);
    }

    public static Font bold(float size) {
        return new Font(FlatInterFont.FAMILY, Font.BOLD, 1).deriveFont(size);
    }

    private static ColorUIResource ui(Color c) {
        return new ColorUIResource(c);
    }

    private static String hex(Color c) {
        return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }
}
