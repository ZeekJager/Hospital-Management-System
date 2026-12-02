package io.github.zeekjager.hms.ui.components;

import io.github.zeekjager.hms.ui.Theme;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** The main call-to-action: a teal-to-indigo gradient button. */
public class PrimaryButton extends JButton {

    private boolean hover;

    public PrimaryButton(String text) {
        this(text, null);
    }

    public PrimaryButton(String text, Icon icon) {
        super(text, icon);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setForeground(Color.WHITE);
        setFont(Theme.semibold(13.5f));
        setIconTextGap(8);
        setBorder(new EmptyBorder(10, 18, 10, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        if (isEnabled()) {
            if (hover || getModel().isRollover()) {
                g2.setColor(Theme.alpha(Theme.PRIMARY, 60));
                g2.fillRoundRect(0, 2, w, h - 1, 14, 14);
            }
            Color from = getModel().isPressed() ? Theme.PRIMARY.darker() : (hover ? Theme.PRIMARY_BRIGHT : Theme.PRIMARY);
            Color to = getModel().isPressed() ? Theme.INDIGO.darker() : Theme.INDIGO;
            g2.setPaint(new GradientPaint(0, 0, from, w, h, to));
        } else {
            g2.setColor(Theme.isDark() ? new Color(0x334155) : new Color(0xCBD5E1));
        }
        g2.fillRoundRect(0, 0, w, h - 1, 14, 14);
        g2.dispose();
        super.paintComponent(g);
    }
}
