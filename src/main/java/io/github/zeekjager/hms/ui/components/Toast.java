package io.github.zeekjager.hms.ui.components;

import io.github.zeekjager.hms.ui.Icons;
import io.github.zeekjager.hms.ui.Theme;
import net.miginfocom.swing.MigLayout;

import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** A short-lived notification that slides in at the bottom-right of the window. */
public final class Toast extends JPanel {

    public enum Kind { SUCCESS, ERROR, INFO }

    private float opacity = 0f;
    private final Color accent;

    private Toast(String message, Kind kind) {
        super(new MigLayout("insets 12 14 12 18, gap 10", "[][grow]"));
        setOpaque(false);
        accent = switch (kind) {
            case SUCCESS -> Theme.SUCCESS;
            case ERROR -> Theme.DANGER;
            case INFO -> Theme.INFO;
        };
        String icon = switch (kind) {
            case SUCCESS -> "check-circle";
            case ERROR -> "alert";
            case INFO -> "info";
        };
        add(new JLabel(Icons.get(icon, 20, accent)));
        JLabel text = new JLabel("<html><div style='width:260px'>" + escape(message) + "</div></html>");
        text.setFont(Theme.semibold(13f));
        text.setForeground(Color.WHITE);
        add(text);
    }

    public static void show(Component anchor, String message, Kind kind) {
        JRootPane root = SwingUtilities.getRootPane(anchor);
        if (root == null) {
            return;
        }
        JLayeredPane layers = root.getLayeredPane();
        Toast toast = new Toast(message, kind);
        Dimension size = toast.getPreferredSize();
        int x = layers.getWidth() - size.width - 24;
        int y = layers.getHeight() - size.height - 24;
        toast.setBounds(x, y + 16, size.width, size.height);
        layers.add(toast, JLayeredPane.POPUP_LAYER);

        long start = System.currentTimeMillis();
        Timer timer = new Timer(15, null);
        timer.addActionListener(e -> {
            long t = System.currentTimeMillis() - start;
            if (t < 200) {
                toast.opacity = t / 200f;
                toast.setLocation(x, y + (int) (16 * (1 - toast.opacity)));
            } else if (t < 3200) {
                toast.opacity = 1f;
                toast.setLocation(x, y);
            } else if (t < 3500) {
                toast.opacity = 1f - (t - 3200) / 300f;
            } else {
                timer.stop();
                layers.remove(toast);
                layers.repaint();
                return;
            }
            toast.repaint();
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0f, Math.min(1f, opacity))));
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(0x0F172A));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
        g2.setColor(accent);
        g2.fillRoundRect(0, 0, 5, getHeight(), 4, 4);
        g2.dispose();
    }

    @Override
    protected void paintChildren(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0f, Math.min(1f, opacity))));
        super.paintChildren(g2);
        g2.dispose();
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
