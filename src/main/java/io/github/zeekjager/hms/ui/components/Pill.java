package io.github.zeekjager.hms.ui.components;

import io.github.zeekjager.hms.data.Appointment;
import io.github.zeekjager.hms.ui.Theme;

import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** A small rounded status label: a tinted background with a coloured dot and text. */
public class Pill extends JLabel {

    private Color color;
    private boolean dot = true;

    public Pill(String text, Color color) {
        super(text);
        this.color = color;
        setFont(Theme.semibold(11.5f));
        setBorder(new EmptyBorder(4, 20, 4, 10));
        setOpaque(false);
    }

    public Pill withoutDot() {
        dot = false;
        setBorder(new EmptyBorder(4, 10, 4, 10));
        return this;
    }

    public void set(String text, Color color) {
        setText(text);
        this.color = color;
        repaint();
    }

    @Override
    public Color getForeground() {
        if (color == null) {
            return super.getForeground();
        }
        return Theme.isDark() ? color.brighter() : color.darker();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.alpha(color, Theme.isDark() ? 50 : 30));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        if (dot) {
            g2.setColor(color);
            int d = 6;
            g2.fillOval(10, (getHeight() - d) / 2, d, d);
        }
        g2.dispose();
        super.paintComponent(g);
    }

    public static Color statusColor(Appointment.Status status) {
        return switch (status) {
            case SCHEDULED -> Theme.INFO;
            case COMPLETED -> Theme.SUCCESS;
            case CANCELLED -> Theme.DANGER;
        };
    }
}
