package io.github.zeekjager.hms.ui.components;

import io.github.zeekjager.hms.ui.Theme;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.util.ArrayList;
import java.util.List;

/** Lightweight Java2D charts that read their colours from the theme at paint time. */
public final class Charts {

    private Charts() {
    }

    public record Point(String label, long value, Color color) {
    }

    private static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    /** Vertical bars with rounded tops; one bar can be highlighted (e.g. today). */
    public static final class Columns extends JComponent {
        private List<Point> points = new ArrayList<>();
        private int highlight = -1;

        public Columns() {
            setPreferredSize(new Dimension(400, 220));
        }

        public void setData(List<Point> points, int highlight) {
            this.points = points;
            this.highlight = highlight;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (points.isEmpty()) {
                return;
            }
            Graphics2D g2 = smooth(g);
            int w = getWidth();
            int h = getHeight();
            int labelH = 34;
            int top = 22;
            int chartH = h - labelH - top;
            long max = Math.max(1, points.stream().mapToLong(Point::value).max().orElse(1));

            g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[]{4f, 4f}, 0f));
            g2.setColor(Theme.border());
            for (int i = 0; i <= 3; i++) {
                int y = top + chartH * i / 3;
                g2.drawLine(0, y, w, y);
            }

            int n = points.size();
            float slot = w / (float) n;
            int barW = (int) Math.min(44, slot * 0.52f);
            g2.setFont(Theme.semibold(12f));
            FontMetrics fm = g2.getFontMetrics();
            for (int i = 0; i < n; i++) {
                Point p = points.get(i);
                int barH = (int) Math.max(6, chartH * (p.value() / (double) max));
                int x = (int) (slot * i + (slot - barW) / 2);
                int y = top + chartH - barH;
                boolean hot = i == highlight;
                if (hot) {
                    g2.setPaint(new GradientPaint(0, y, Theme.PRIMARY_BRIGHT, 0, y + barH, Theme.INDIGO));
                } else {
                    g2.setColor(Theme.alpha(Theme.PRIMARY_BRIGHT, Theme.isDark() ? 70 : 55));
                }
                g2.fillRoundRect(x, y, barW, barH, 12, 12);

                String value = String.valueOf(p.value());
                g2.setColor(hot ? Theme.text() : Theme.muted());
                g2.drawString(value, x + (barW - fm.stringWidth(value)) / 2, y - 7);

                g2.setFont(hot ? Theme.bold(12f) : Theme.regular(12f));
                FontMetrics lm = g2.getFontMetrics();
                g2.setColor(hot ? Theme.PRIMARY_BRIGHT : Theme.muted());
                g2.drawString(p.label(), x + (barW - lm.stringWidth(p.label())) / 2, h - 10);
                g2.setFont(Theme.semibold(12f));
            }
            g2.dispose();
        }
    }

    /** A donut with the total in the middle. */
    public static final class Donut extends JComponent {
        private List<Point> points = new ArrayList<>();
        private String caption = "";

        public Donut() {
            setPreferredSize(new Dimension(170, 170));
        }

        public void setData(List<Point> points, String caption) {
            this.points = points;
            this.caption = caption;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            int size = Math.min(getWidth(), getHeight()) - 8;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;
            float thickness = size * 0.15f;
            long total = points.stream().mapToLong(Point::value).sum();

            g2.setStroke(new BasicStroke(thickness, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
            float inset = thickness / 2;
            g2.setColor(Theme.subtle());
            g2.draw(new Arc2D.Float(x + inset, y + inset, size - thickness, size - thickness, 0, 360, Arc2D.OPEN));
            if (total > 0) {
                double start = 90;
                for (Point p : points) {
                    double extent = -360.0 * p.value() / total;
                    if (p.value() > 0) {
                        g2.setColor(p.color());
                        double gap = points.size() > 1 ? 1.6 : 0;
                        g2.draw(new Arc2D.Double(x + inset, y + inset, size - thickness, size - thickness,
                                start - gap / 2, extent + gap, Arc2D.OPEN));
                    }
                    start += extent;
                }
            }
            String number = String.format("%,d", total);
            g2.setFont(Theme.bold(size * 0.2f));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Theme.text());
            int cy = getHeight() / 2;
            g2.drawString(number, (getWidth() - fm.stringWidth(number)) / 2, cy + fm.getAscent() / 2 - 8);
            g2.setFont(Theme.regular(12f));
            FontMetrics cm = g2.getFontMetrics();
            g2.setColor(Theme.muted());
            g2.drawString(caption, (getWidth() - cm.stringWidth(caption)) / 2, cy + 20);
            g2.dispose();
        }
    }

    /** Horizontal progress bars with a label and count on each row. */
    public static final class Bars extends JComponent {
        private List<Point> points = new ArrayList<>();

        public Bars() {
            setPreferredSize(new Dimension(300, 200));
        }

        public void setData(List<Point> points) {
            this.points = points;
            setPreferredSize(new Dimension(300, Math.max(60, points.size() * 42)));
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            long max = Math.max(1, points.stream().mapToLong(Point::value).max().orElse(1));
            int w = getWidth();
            int row = 42;
            for (int i = 0; i < points.size(); i++) {
                Point p = points.get(i);
                int y = i * row;
                g2.setFont(Theme.semibold(12.5f));
                g2.setColor(Theme.text());
                g2.drawString(p.label(), 0, y + 14);
                String value = String.valueOf(p.value());
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(Theme.muted());
                g2.drawString(value, w - fm.stringWidth(value), y + 14);
                g2.setColor(Theme.subtle());
                g2.fillRoundRect(0, y + 22, w, 8, 8, 8);
                int filled = (int) Math.max(8, w * (p.value() / (double) max));
                g2.setPaint(new GradientPaint(0, 0, p.color(), filled, 0, p.color().brighter()));
                g2.fillRoundRect(0, y + 22, filled, 8, 8, 8);
            }
            g2.dispose();
        }
    }
}
