package io.github.zeekjager.hms.ui.components;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.MultipleGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Deep teal-to-indigo backdrop with soft glows, a dot grid and a heartbeat
 * line. Used for the sign-in hero and the dashboard welcome banner.
 */
public class GradientPanel extends JPanel {

    private final int arc;
    private final float pulseY;

    /**
     * @param arc    corner radius, 0 for a square panel
     * @param pulseY vertical position of the heartbeat line as a fraction of the height
     */
    public GradientPanel(LayoutManager layout, int arc, float pulseY) {
        super(layout);
        this.arc = arc;
        this.pulseY = pulseY;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        Shape clip = new RoundRectangle2D.Float(0, 0, w, h, arc, arc);
        g2.clip(clip);

        g2.setPaint(new GradientPaint(0, 0, new Color(0x0F766E), w, h, new Color(0x312E81)));
        g2.fillRect(0, 0, w, h);

        glow(g2, w * 0.85f, h * 0.1f, Math.max(w, h) * 0.55f, new Color(20, 184, 166, 150));
        glow(g2, w * 0.05f, h * 0.95f, Math.max(w, h) * 0.5f, new Color(139, 92, 246, 120));

        g2.setColor(new Color(255, 255, 255, 16));
        for (int x = 12; x < w; x += 22) {
            for (int y = 12; y < h; y += 22) {
                g2.fillOval(x, y, 2, 2);
            }
        }

        Path2D pulse = heartbeat(w, h * pulseY, Math.min(h * 0.16f, 46));
        g2.setStroke(new BasicStroke(9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(94, 234, 212, 30));
        g2.draw(pulse);
        g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setPaint(new GradientPaint(0, 0, new Color(255, 255, 255, 40), w, 0, new Color(153, 246, 228, 230)));
        g2.draw(pulse);
        g2.dispose();
    }

    private static void glow(Graphics2D g2, float cx, float cy, float radius, Color color) {
        g2.setPaint(new RadialGradientPaint(new Point2D.Float(cx, cy), radius, new float[]{0f, 1f},
                new Color[]{color, new Color(color.getRed(), color.getGreen(), color.getBlue(), 0)},
                MultipleGradientPaint.CycleMethod.NO_CYCLE));
        g2.fillOval((int) (cx - radius), (int) (cy - radius), (int) (radius * 2), (int) (radius * 2));
    }

    /** A flat line with two ECG complexes. */
    private static Path2D heartbeat(int w, float y, float amp) {
        Path2D p = new Path2D.Float();
        p.moveTo(0, y);
        float[] starts = {w * 0.42f, w * 0.72f};
        for (float s : starts) {
            p.lineTo(s, y);
            p.lineTo(s + 10, y - amp * 0.25f);
            p.lineTo(s + 18, y);
            p.lineTo(s + 26, y);
            p.lineTo(s + 34, y + amp * 0.35f);
            p.lineTo(s + 44, y - amp);
            p.lineTo(s + 54, y + amp * 0.6f);
            p.lineTo(s + 62, y);
            p.lineTo(s + 80, y);
            p.quadTo(s + 92, y - amp * 0.35f, s + 104, y);
        }
        p.lineTo(w, y);
        return p;
    }
}
