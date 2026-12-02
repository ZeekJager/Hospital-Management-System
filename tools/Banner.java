import io.github.zeekjager.hms.ui.Icons;
import io.github.zeekjager.hms.ui.Theme;
import io.github.zeekjager.hms.ui.components.GradientPanel;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.AlphaComposite;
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

                JPanel bg = new GradientPanel(null, 0, 0.88f);
                bg.setSize(w, h);
                bg.paint(g);

                Icons.app(56).paintIcon(null, g, 64, 70);
                g.setColor(Color.WHITE);
                g.setFont(Theme.semibold(22f));
                g.drawString("HiLCoE Medical Group", 136, 108);

                g.setFont(Theme.bold(54f));
                g.drawString("Hospital", 64, 220);
                g.drawString("Management", 64, 284);
                g.setColor(new Color(0x99F6E4));
                g.drawString("System", 64, 348);

                g.setFont(Theme.regular(20f));
                g.setColor(new Color(255, 255, 255, 215));
                g.drawString("Role-based desktop app for doctors,", 64, 404);
                g.drawString("patients, receptionists and admins.", 64, 432);

                String[] chips = {"Java 17", "Swing + FlatLaf", "MySQL 8", "BCrypt"};
                int x = 64;
                g.setFont(Theme.semibold(15f));
                for (String chip : chips) {
                    int cw = g.getFontMetrics().stringWidth(chip) + 28;
                    g.setColor(new Color(255, 255, 255, 34));
                    g.fillRoundRect(x, 470, cw, 34, 34, 34);
                    g.setColor(new Color(255, 255, 255, 70));
                    g.drawRoundRect(x, 470, cw - 1, 33, 34, 34);
                    g.setColor(Color.WHITE);
                    g.drawString(chip, x + 14, 493);
                    x += cw + 10;
                }

                int sx = 560;
                int sy = 96;
                int sw = 840;
                int sh = sw * shot.getHeight() / shot.getWidth();
                for (int i = 18; i > 0; i -= 2) {
                    g.setColor(new Color(2, 6, 23, 10));
                    g.fill(new RoundRectangle2D.Float(sx - i, sy - i + 10, sw + 2 * i, sh + 2 * i, 30 + i, 30 + i));
                }
                Graphics2D clip = (Graphics2D) g.create();
                clip.setClip(new RoundRectangle2D.Float(sx, sy, sw, sh, 18, 18));
                clip.drawImage(shot, sx, sy, sw, sh, null);
                clip.dispose();
                g.setComposite(AlphaComposite.SrcOver.derive(0.35f));
                g.setColor(Color.WHITE);
                g.draw(new RoundRectangle2D.Float(sx, sy, sw, sh, 18, 18));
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
