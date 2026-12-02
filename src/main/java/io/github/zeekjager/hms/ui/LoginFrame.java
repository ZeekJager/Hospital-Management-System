package io.github.zeekjager.hms.ui;

import com.formdev.flatlaf.FlatClientProperties;
import io.github.zeekjager.hms.data.AccountService;
import io.github.zeekjager.hms.data.Role;
import io.github.zeekjager.hms.data.User;
import io.github.zeekjager.hms.ui.components.Async;
import io.github.zeekjager.hms.ui.components.GradientPanel;
import io.github.zeekjager.hms.ui.components.PrimaryButton;
import net.miginfocom.swing.MigLayout;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/** Split-screen sign-in: brand hero on the left, role picker and credentials on the right. */
public final class LoginFrame extends JFrame {

    /** Demo usernames from db/seed.sql; every demo account uses the password demo1234. */
    private static final Map<Role, String> DEMO_USERS = Map.of(
            Role.ADMIN, "admin",
            Role.DOCTOR, "dr.abebe",
            Role.RECEPTIONIST, "reception",
            Role.PATIENT, "kalkidan");
    private static final String DEMO_PASSWORD = "demo1234";

    private final AccountService accounts = new AccountService();
    private final Map<Role, RoleTile> tiles = new EnumMap<>(Role.class);
    private final JTextField username = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JLabel error = new JLabel(" ");
    private final PrimaryButton signIn = new PrimaryButton("Sign in", Icons.get("arrow-right", 18, Color.WHITE));
    private Role role = Role.ADMIN;

    public LoginFrame() {
        super("HiLCoE Medical Group · Sign in");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImages(Icons.appImages());
        JPanel root = new JPanel(new MigLayout("insets 0, gap 0, fill", "[46%!][grow,fill]", "[grow,fill]"));
        root.add(hero());
        root.add(form());
        setContentPane(root);
        getRootPane().setDefaultButton(signIn);
        setSize(1180, 740);
        setMinimumSize(new Dimension(1000, 680));
        setLocationRelativeTo(null);
        selectRole(Role.ADMIN);
    }

    private JComponent hero() {
        GradientPanel hero = new GradientPanel(
                new MigLayout("insets 44 52 40 52, fillx, wrap", "[grow]", "[]push[]18[]26[]push[]"), 0, 0.79f);

        JPanel brand = new JPanel(new MigLayout("insets 0, gap 12"));
        brand.setOpaque(false);
        brand.add(new JLabel(Icons.app(40)));
        JLabel name = new JLabel("<html><b>HiLCoE</b> Medical Group</html>");
        name.setFont(Theme.regular(17f));
        name.setForeground(Color.WHITE);
        brand.add(name);
        hero.add(brand);

        JLabel headline = new JLabel("<html>Every patient.<br>Every doctor.<br><span style='color:#99F6E4'>One calm dashboard.</span></html>");
        headline.setFont(Theme.bold(40f));
        headline.setForeground(Color.WHITE);
        hero.add(headline);

        JLabel sub = new JLabel("<html><div style='width:360px'>Register patients, manage staff and book appointments "
                + "without double-booking, in four role-based workspaces.</div></html>");
        sub.setFont(Theme.regular(15f));
        sub.setForeground(new Color(255, 255, 255, 200));
        hero.add(sub);

        JPanel chips = new JPanel(new MigLayout("insets 0, gap 8"));
        chips.setOpaque(false);
        for (String chip : new String[]{"Role-based access", "Live scheduling", "BCrypt passwords"}) {
            chips.add(new HeroChip(chip));
        }
        hero.add(chips);

        JPanel stats = new JPanel(new MigLayout("insets 0, gap 36"));
        stats.setOpaque(false);
        stats.add(stat("4", "roles"));
        stats.add(stat("10", "specialties"));
        stats.add(stat("16", "slots a day"));
        hero.add(stats);
        return hero;
    }

    private static JComponent stat(String number, String label) {
        JLabel l = new JLabel("<html><span style='font-size:20px'><b>" + number + "</b></span><br>"
                + "<span style='color:#CBD5E1'>" + label + "</span></html>");
        l.setFont(Theme.regular(13f));
        l.setForeground(Color.WHITE);
        return l;
    }

    private JComponent form() {
        JPanel outer = new JPanel(new MigLayout("insets 0, fill", "[center]", "[center]")) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Theme.card());
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        JPanel form = new JPanel(new MigLayout("insets 0, wrap, width 400!", "[grow,fill]", ""));
        form.setOpaque(false);

        JLabel title = new JLabel("Welcome back");
        title.setFont(Theme.bold(30f));
        form.add(title, "gapbottom 4");
        JLabel sub = new JLabel("Choose how you're signing in, then enter your details.");
        sub.setFont(Theme.regular(14f));
        sub.setForeground(Theme.muted());
        form.add(sub, "gapbottom 26");

        form.add(label("Sign in as"), "gapbottom 8");
        JPanel roles = new JPanel(new MigLayout("insets 0, gap 10, wrap 2", "[grow,fill,sg][grow,fill,sg]"));
        roles.setOpaque(false);
        for (Role r : Role.values()) {
            RoleTile tile = new RoleTile(r);
            tiles.put(r, tile);
            roles.add(tile, "h 62!");
        }
        form.add(roles, "gapbottom 22");

        form.add(label("Username"), "gapbottom 6");
        username.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, Icons.muted("user", 17));
        username.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Your username");
        username.setFont(Theme.regular(14f));
        form.add(username, "h 44!, gapbottom 14");

        form.add(label("Password"), "gapbottom 6");
        password.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, Icons.muted("lock", 17));
        password.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Your password");
        password.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
        password.setFont(Theme.regular(14f));
        form.add(password, "h 44!, gapbottom 6");

        error.setFont(Theme.semibold(12.5f));
        error.setForeground(Theme.DANGER);
        form.add(error, "gapbottom 8");

        signIn.setHorizontalTextPosition(JButton.LEFT);
        signIn.setFont(Theme.semibold(15f));
        signIn.addActionListener(e -> signIn());
        form.add(signIn, "h 48!, gapbottom 22");

        JPanel demo = new JPanel(new MigLayout("insets 12 14 12 14, fillx", "[grow][]")) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.alpha(Theme.PRIMARY, Theme.isDark() ? 40 : 18));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        demo.setOpaque(false);
        JLabel hint = new JLabel("<html><b>Trying it out?</b> Fill in the demo account for the selected role.</html>");
        hint.setFont(Theme.regular(12.5f));
        hint.setIcon(Icons.get("sparkles", 18, Theme.PRIMARY_BRIGHT));
        hint.setIconTextGap(10);
        demo.add(hint, "growx, wmin 0");
        JButton fill = new JButton("Use demo");
        fill.setFont(Theme.semibold(12.5f));
        fill.setForeground(Theme.PRIMARY_BRIGHT);
        fill.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        fill.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        fill.addActionListener(e -> {
            username.setText(DEMO_USERS.get(role));
            password.setText(DEMO_PASSWORD);
            error.setText(" ");
        });
        demo.add(fill);
        form.add(demo);

        outer.add(form);
        return outer;
    }

    private static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.semibold(13f));
        return l;
    }

    private void selectRole(Role r) {
        role = r;
        tiles.forEach((key, tile) -> tile.setSelected(key == r));
        username.requestFocusInWindow();
    }

    private void signIn() {
        String user = username.getText().trim();
        String pass = new String(password.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            error.setText("Enter your username and password.");
            return;
        }
        signIn.setEnabled(false);
        signIn.setText("Signing in…");
        error.setText(" ");
        Role chosen = role;
        new SwingWorker<Optional<User>, Void>() {
            @Override
            protected Optional<User> doInBackground() {
                return accounts.login(chosen, user, pass);
            }

            @Override
            protected void done() {
                signIn.setEnabled(true);
                signIn.setText("Sign in");
                try {
                    Optional<User> result = get();
                    if (result.isPresent()) {
                        dispose();
                        new MainFrame(result.get()).setVisible(true);
                    } else {
                        error.setText("That username and password don't match a " + chosen.label().toLowerCase() + " account.");
                        password.selectAll();
                        password.requestFocusInWindow();
                    }
                } catch (Exception e) {
                    Throwable cause = e.getCause() == null ? e : e.getCause();
                    error.setText("<html>" + Async.message(cause) + "</html>");
                }
            }
        }.execute();
    }

    /** A selectable card for one role. */
    private final class RoleTile extends JPanel {
        private final Role tileRole;
        private boolean selected;
        private boolean hover;

        RoleTile(Role role) {
            super(new MigLayout("insets 10 12 10 12, gap 10", "[][grow]", "[]0[]"));
            this.tileRole = role;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            JLabel icon = new JLabel(Icons.get(iconFor(role), 20, () -> selected ? Theme.PRIMARY_BRIGHT : Theme.muted()));
            add(icon, "spany 2, aligny center");
            JLabel name = new JLabel(role.label());
            name.setFont(Theme.semibold(13.5f));
            add(name, "wrap");
            JLabel desc = new JLabel(role.description());
            desc.setFont(Theme.regular(11.5f));
            desc.setForeground(Theme.muted());
            add(desc);
            setBorder(new EmptyBorder(0, 0, 0, 0));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    selectRole(tileRole);
                }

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

        void setSelected(boolean selected) {
            this.selected = selected;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (selected) {
                g2.setColor(Theme.alpha(Theme.PRIMARY_BRIGHT, Theme.isDark() ? 40 : 22));
                g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
                g2.setColor(Theme.PRIMARY_BRIGHT);
                g2.setStroke(new java.awt.BasicStroke(1.6f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 14, 14);
            } else {
                g2.setColor(hover ? Theme.subtle() : Theme.card());
                g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
                g2.setColor(Theme.border());
                g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
            }
            g2.dispose();
        }
    }

    /** Translucent rounded label used on the hero. */
    private static final class HeroChip extends JLabel {
        HeroChip(String text) {
            super(text);
            setFont(Theme.semibold(12.5f));
            setForeground(Color.WHITE);
            setIcon(Icons.get("check", 14, new Color(0x99F6E4)));
            setIconTextGap(6);
            setBorder(new EmptyBorder(6, 12, 6, 12));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(255, 255, 255, 28));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.setColor(new Color(255, 255, 255, 50));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static String iconFor(Role role) {
        return switch (role) {
            case ADMIN -> "shield";
            case DOCTOR -> "stethoscope";
            case RECEPTIONIST -> "headset";
            case PATIENT -> "user";
        };
    }
}
