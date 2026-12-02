package io.github.zeekjager.hms.ui.components;

import io.github.zeekjager.hms.ui.Icons;
import io.github.zeekjager.hms.ui.Theme;
import net.miginfocom.swing.MigLayout;

import javax.swing.JComponent;
import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** A KPI tile: tinted icon, big number, label and a short caption. */
public class StatCard extends Card {

    private final JLabel value = new JLabel("–");
    private final JLabel caption = new JLabel(" ");

    public StatCard(String label, String icon, Color accent) {
        super(new MigLayout("insets 0, gap 0, fillx", "[grow][]", "[]10[]2[]"));
        JLabel title = new JLabel(label);
        title.setFont(Theme.semibold(13f));
        title.setForeground(Theme.muted());
        add(title, "aligny top");
        add(new IconTile(icon, accent), "wrap");
        value.setFont(Theme.bold(30f));
        add(value, "span, wrap");
        caption.setFont(Theme.regular(12f));
        caption.setForeground(accent);
        add(caption, "span");
    }

    public void set(long number, String note) {
        value.setText(String.format("%,d", number));
        caption.setText(note);
    }

    @Override
    public void updateUI() {
        super.updateUI();
        if (value != null) {
            value.setForeground(Theme.text());
        }
    }

    /** Rounded square with a translucent accent and an icon. */
    static final class IconTile extends JComponent {
        private final Color accent;
        private final javax.swing.Icon icon;

        IconTile(String icon, Color accent) {
            this.accent = accent;
            this.icon = Icons.get(icon, 20, accent);
            setPreferredSize(new Dimension(42, 42));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.alpha(accent, Theme.isDark() ? 45 : 26));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            icon.paintIcon(this, g2, (getWidth() - 20) / 2, (getHeight() - 20) / 2);
            g2.dispose();
        }
    }
}
