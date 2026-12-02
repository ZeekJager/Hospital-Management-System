package io.github.zeekjager.hms.ui.components;

import io.github.zeekjager.hms.ui.Theme;

import javax.swing.JComponent;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/** A pill-shaped segmented control (e.g. All / Scheduled / Completed / Cancelled). */
public class Segmented extends JComponent {

    private final List<String> labels;
    private final List<Integer> widths = new ArrayList<>();
    private int selected;
    private int hover = -1;
    private IntConsumer listener = i -> { };

    public Segmented(List<String> labels) {
        this.labels = new ArrayList<>(labels);
        setFont(Theme.semibold(12.5f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int i = indexAt(e.getX());
                if (i >= 0) {
                    setSelected(i);
                    listener.accept(i);
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                hover = indexAt(e.getX());
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = -1;
                repaint();
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    public void onChange(IntConsumer listener) {
        this.listener = listener;
    }

    public void setLabel(int i, String label) {
        labels.set(i, label);
        revalidate();
        repaint();
    }

    public int selected() {
        return selected;
    }

    public void setSelected(int i) {
        selected = i;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        widths.clear();
        int total = 8;
        for (String l : labels) {
            int w = fm.stringWidth(l) + 28;
            widths.add(w);
            total += w;
        }
        return new Dimension(total, 40);
    }

    private int indexAt(int x) {
        getPreferredSize();
        int pos = 4;
        for (int i = 0; i < widths.size(); i++) {
            if (x >= pos && x < pos + widths.get(i)) {
                return i;
            }
            pos += widths.get(i);
        }
        return -1;
    }

    @Override
    protected void paintComponent(Graphics g) {
        getPreferredSize();
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int h = getHeight();
        g2.setColor(Theme.isDark() ? Theme.card() : new java.awt.Color(0xE9EEF5));
        g2.fillRoundRect(0, 0, getWidth(), h, 14, 14);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int x = 4;
        for (int i = 0; i < labels.size(); i++) {
            int w = widths.get(i);
            if (i == selected) {
                g2.setColor(Theme.isDark() ? Theme.subtle() : java.awt.Color.WHITE);
                g2.fillRoundRect(x, 4, w, h - 8, 10, 10);
                g2.setColor(Theme.alpha(Theme.text(), 14));
                g2.drawRoundRect(x, 4, w, h - 9, 10, 10);
            }
            g2.setColor(i == selected ? Theme.text() : (i == hover ? Theme.text() : Theme.muted()));
            String l = labels.get(i);
            g2.drawString(l, x + (w - fm.stringWidth(l)) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
            x += w;
        }
        g2.dispose();
    }
}
