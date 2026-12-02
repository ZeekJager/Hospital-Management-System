package io.github.zeekjager.hms.ui.components;

import io.github.zeekjager.hms.ui.Theme;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/** A rounded surface with a hairline border and a soft shadow. */
public class Card extends JPanel {

    private static final int ARC = 20;
    private static final int SHADOW = 3;

    public Card(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(new EmptyBorder(20, 22, 20 + SHADOW, 22));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight() - SHADOW;
        if (!Theme.isDark()) {
            for (int i = SHADOW; i > 0; i--) {
                g2.setColor(new java.awt.Color(15, 23, 42, 7 * (SHADOW - i + 1)));
                g2.fill(new RoundRectangle2D.Float(0, i, w, h, ARC, ARC));
            }
        }
        g2.setColor(Theme.card());
        g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, ARC, ARC));
        g2.setColor(Theme.border());
        g2.draw(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, ARC, ARC));
        g2.dispose();
    }
}
