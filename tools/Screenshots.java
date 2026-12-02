import io.github.zeekjager.hms.data.AccountService;
import io.github.zeekjager.hms.data.Role;
import io.github.zeekjager.hms.data.User;
import io.github.zeekjager.hms.ui.LoginFrame;
import io.github.zeekjager.hms.ui.MainFrame;
import io.github.zeekjager.hms.ui.Theme;

import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.JDialog;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * Renders the real windows against the demo database and saves PNGs for the README.
 *
 * <pre>
 * docker compose up -d
 * java -cp target/hms.jar tools/Screenshots.java docs/screenshots
 * </pre>
 */
public class Screenshots {

    private static Path out;

    public static void main(String[] args) throws Exception {
        out = Path.of(args.length > 0 ? args[0] : "docs/screenshots");
        Files.createDirectories(out);
        AccountService accounts = new AccountService();

        edt(() -> Theme.install(false));
        LoginFrame login = edt(() -> {
            LoginFrame f = new LoginFrame();
            f.setVisible(true);
            return f;
        });
        settle(900);
        capture(login, "login");
        edt(login::dispose);

        MainFrame admin = open(accounts.login(Role.ADMIN, "admin", "demo1234").orElseThrow());
        for (String page : new String[]{"dashboard", "doctors", "patients", "receptionists", "appointments", "book", "profile"}) {
            edt(() -> admin.navigate(page));
            settle(1300);
            capture(admin, page);
        }
        edt(() -> admin.navigate("doctors"));
        settle(1000);
        edt(() -> click(admin, "Add doctor"));
        settle(1200);
        JDialog form = edt(() -> {
            for (Window w : Window.getWindows()) {
                if (w instanceof JDialog d && d.isShowing()) {
                    return d;
                }
            }
            return null;
        });
        if (form != null) {
            capture(form, "doctor-form");
            edt(form::dispose);
        }

        edt(admin::toggleTheme);
        settle(1500);
        for (String page : new String[]{"dashboard", "appointments"}) {
            edt(() -> admin.navigate(page));
            settle(1300);
            capture(admin, page + "-dark");
        }
        edt(admin::dispose);
        edt(() -> Theme.install(false));

        MainFrame doctor = open(accounts.login(Role.DOCTOR, "dr.abebe", "demo1234").orElseThrow());
        capture(doctor, "doctor-dashboard");
        edt(doctor::dispose);

        MainFrame patient = open(accounts.login(Role.PATIENT, "kalkidan", "demo1234").orElseThrow());
        edt(() -> patient.navigate("book"));
        settle(1300);
        capture(patient, "patient-booking");
        edt(patient::dispose);
        System.exit(0);
    }

    private static MainFrame open(User user) throws Exception {
        MainFrame frame = edt(() -> {
            MainFrame f = new MainFrame(user);
            f.setVisible(true);
            return f;
        });
        settle(1500);
        return frame;
    }

    private static void click(Container root, String text) {
        for (Component c : root.getComponents()) {
            if (c instanceof AbstractButton b && text.equals(b.getText())) {
                SwingUtilities.invokeLater(b::doClick);
                return;
            }
            if (c instanceof Container child) {
                click(child, text);
            }
        }
    }

    private static void capture(Window window, String name) throws Exception {
        double scale = window.getGraphicsConfiguration().getDefaultTransform().getScaleX();
        BufferedImage image = edt(() -> {
            BufferedImage img = new BufferedImage((int) (window.getWidth() * scale), (int) (window.getHeight() * scale),
                    BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
            g.scale(scale, scale);
            window.paint(g);
            g.dispose();
            return img;
        });
        ImageIO.write(image, "png", out.resolve(name + ".png").toFile());
        System.out.println("saved " + name + ".png (" + image.getWidth() + "x" + image.getHeight() + ")");
    }

    private static void settle(long millis) throws Exception {
        Thread.sleep(millis);
        SwingUtilities.invokeAndWait(() -> { });
    }

    private static void edt(Runnable r) throws Exception {
        SwingUtilities.invokeAndWait(r);
    }

    private static <T> T edt(Supplier<T> s) throws Exception {
        AtomicReference<T> ref = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> ref.set(s.get()));
        return ref.get();
    }
}
