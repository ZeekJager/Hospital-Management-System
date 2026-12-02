package io.github.zeekjager.hms.ui.components;

import io.github.zeekjager.hms.ui.Theme;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Round avatar with initials on a colour picked from the name. */
public class Avatar extends JComponent {

    private String name;
    private final int size;

    public Avatar(String name, int size) {
        this.name = name;
        this.size = size;
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(getPreferredSize());
    }

    public void setName(String name) {
        this.name = name;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        paintAvatar((Graphics2D) g, name, 0, 0, size);
    }

    public static void paintAvatar(Graphics2D g, String name, int x, int y, int size) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Color base = Theme.colorFor(name);
        g2.setPaint(new GradientPaint(x, y, base.brighter(), x + size, y + size, base.darker()));
        g2.fillOval(x, y, size, size);
        g2.setColor(Color.WHITE);
        g2.setFont(Theme.semibold(size * 0.38f));
        String initials = initials(name);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(initials, x + (size - fm.stringWidth(initials)) / 2f,
                y + (size - fm.getHeight()) / 2f + fm.getAscent());
        g2.dispose();
    }

    public static String initials(String name) {
        if (name == null || name.isBlank()) {
            return "?";
        }
        String[] parts = name.trim().replaceFirst("^Dr\\.\\s*", "").split("\\s+");
        String first = parts[0].substring(0, 1);
        String last = parts.length > 1 ? parts[parts.length - 1].substring(0, 1) : "";
        return (first + last).toUpperCase();
    }
}
