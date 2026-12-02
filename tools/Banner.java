import io.github.zeekjager.hms.ui.Icons;
import io.github.zeekjager.hms.ui.Theme;

import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Draws the 1280x640 social preview / README banner from a dashboard screenshot.
 *
 * <pre>java -cp target/hms.jar tools/Banner.java docs/screenshots/dashboard.png docs/banner.png</pre>
 */
public class Banner {

    public static void main(String[] args) throws Exception {
        BufferedImage shot = ImageIO.read(new File(args[0]));
        File out = new File(args[1]);
        SwingUtilities.invokeAndWait(() -> {
            try {
                Theme.install(false);
                int w = 1280;
                int h = 640;
                BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
                Graphics2D g = img.createGraphics();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                // Calm and plain: a light page, the app's name in one colour, and the real
                // dashboard doing the talking.
                g.setColor(new Color(0xF4F6F8));
                g.fillRect(0, 0, w, h);

                Icons.app(36).paintIcon(null, g, 64, 64);
                g.setColor(new Color(0x0F172A));
                g.setFont(Theme.bold(30f));
                g.drawString("Hospital Management System", 112, 92);
                g.setFont(Theme.regular(17f));
                g.setColor(new Color(0x475569));
                g.drawString("Java 17 desktop app for a clinic: staff, patients and double-booking-safe appointments.", 64, 136);

                int sx = 64;
                int sy = 172;
                int sw = w - 2 * sx;
                int sh = h - sy;
                // Show the top of the dashboard at full width, cropped at the bottom edge.
                int srcH = shot.getWidth() * sh / sw;
                BufferedImage top = shot.getSubimage(0, 0, shot.getWidth(), Math.min(srcH, shot.getHeight()));
                for (int i = 12; i > 0; i -= 2) {
                    g.setColor(new Color(15, 23, 42, 6));
                    g.fill(new RoundRectangle2D.Float(sx - i, sy - i + 6, sw + 2 * i, sh + 2 * i, 20 + i, 20 + i));
                }
                Graphics2D clip = (Graphics2D) g.create();
                clip.setClip(new RoundRectangle2D.Float(sx, sy, sw, sh + 40, 14, 14));
                clip.drawImage(top, sx, sy, sw, sh, null);
                clip.dispose();
                g.setColor(new Color(0xD7DEE6));
                g.draw(new RoundRectangle2D.Float(sx, sy, sw - 1, sh + 40, 14, 14));
                g.dispose();
                ImageIO.write(img, "png", out);
                System.out.println("saved " + out);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        System.exit(0);
    }
}
