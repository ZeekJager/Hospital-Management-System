package io.github.zeekjager.hms.ui;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.extras.FlatAnimatedLafChange;
import io.github.zeekjager.hms.data.EntityType;
import io.github.zeekjager.hms.data.Role;
import io.github.zeekjager.hms.data.User;
import io.github.zeekjager.hms.ui.components.Buttons;
import io.github.zeekjager.hms.ui.components.Labels;
import io.github.zeekjager.hms.ui.pages.AppointmentsPage;
import io.github.zeekjager.hms.ui.pages.BookingPage;
import io.github.zeekjager.hms.ui.pages.DashboardPage;
import io.github.zeekjager.hms.ui.pages.EntityPage;
import io.github.zeekjager.hms.ui.pages.Page;
import io.github.zeekjager.hms.ui.pages.ProfilePage;
import net.miginfocom.swing.MigLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The signed-in workspace: sidebar, header and the role's pages. */
public final class MainFrame extends JFrame {

    public static final String DASHBOARD = "dashboard";
    public static final String APPOINTMENTS = "appointments";
    public static final String BOOK = "book";
    public static final String PROFILE = "profile";

    private User user;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, Page> pages = new LinkedHashMap<>();
    private final JLabel title = Labels.title("", 24f);
    private final JLabel subtitle = Labels.muted("", 13.5f);
    private final JButton themeToggle = Buttons.icon("moon", "Switch to dark mode");
    private final Sidebar sidebar;
    private String current;

    public MainFrame(User user) {
        super("HiLCoE Medical Group · " + user.role().label());
        this.user = user;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImages(Icons.appImages());

        for (Page page : pagesFor(user.role())) {
            pages.put(page.id(), page);
            content.add(page, page.id());
        }
        content.setOpaque(false);

        sidebar = new Sidebar(user, new ArrayList<>(pages.values()), this::navigate, this::signOut);

        JPanel main = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Theme.background());
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        main.add(header(), BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);

        JPanel root = new JPanel(new BorderLayout());
        root.add(sidebar, BorderLayout.WEST);
        root.add(main, BorderLayout.CENTER);
        setContentPane(root);

        setSize(1400, 880);
        setMinimumSize(new Dimension(1180, 720));
        setLocationRelativeTo(null);
        updateThemeToggle();
        navigate(DASHBOARD);
    }

    private List<Page> pagesFor(Role role) {
        List<Page> list = new ArrayList<>();
        list.add(new DashboardPage(this));
        switch (role) {
            case ADMIN -> {
                list.add(new EntityPage(this, EntityType.DOCTOR, true));
                list.add(new EntityPage(this, EntityType.PATIENT, true));
                list.add(new EntityPage(this, EntityType.RECEPTIONIST, true));
                list.add(new AppointmentsPage(this));
                list.add(new BookingPage(this));
            }
            case RECEPTIONIST -> {
                list.add(new AppointmentsPage(this));
                list.add(new BookingPage(this));
                list.add(new EntityPage(this, EntityType.PATIENT, true));
                list.add(new EntityPage(this, EntityType.DOCTOR, false));
            }
            case DOCTOR -> {
                list.add(new AppointmentsPage(this));
                list.add(new EntityPage(this, EntityType.PATIENT, false));
                list.add(new EntityPage(this, EntityType.DOCTOR, false));
            }
            case PATIENT -> {
                list.add(new AppointmentsPage(this));
                list.add(new BookingPage(this));
                list.add(new EntityPage(this, EntityType.DOCTOR, false));
            }
        }
        list.add(new ProfilePage(this));
        return list;
    }

    private JPanel header() {
        JPanel header = new JPanel(new MigLayout("insets 26 34 18 34, fillx, gap 10", "[grow][][]", "[]2[]"));
        header.setOpaque(false);
        header.add(title, "wrap");
        header.add(subtitle, "cell 0 1");

        JLabel date = Labels.themed(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")),
                Theme.semibold(12.5f), Theme::muted);
        date.setIcon(Icons.muted("calendar", 16));
        date.setIconTextGap(8);
        header.add(date, "cell 1 0, spany 2, aligny center, gapright 8");

        themeToggle.addActionListener(e -> toggleTheme());
        header.add(themeToggle, "cell 2 0, spany 2, aligny center");
        return header;
    }

    public User user() {
        return user;
    }

    /** Called after the user edits their own name. */
    public void setUser(User updated) {
        user = updated;
        sidebar.setUserName(updated.displayName());
    }

    public void navigate(String id) {
        Page page = pages.get(id);
        if (page == null) {
            return;
        }
        current = id;
        cards.show(content, id);
        title.setText(page.title());
        subtitle.setText(page.subtitle());
        sidebar.select(id);
        page.refresh();
    }

    public boolean hasPage(String id) {
        return pages.containsKey(id);
    }

    /** Refreshes the subtitle after a page's data changed. */
    public void pageUpdated(Page page) {
        if (page.id().equals(current)) {
            subtitle.setText(page.subtitle());
        }
    }

    public void toggleTheme() {
        FlatAnimatedLafChange.showSnapshot();
        Theme.install(!Theme.isDark());
        FlatLaf.updateUI();
        FlatAnimatedLafChange.hideSnapshotWithAnimation();
        updateThemeToggle();
    }

    private void updateThemeToggle() {
        themeToggle.setIcon(Icons.text(Theme.isDark() ? "sun" : "moon", 19));
        themeToggle.setToolTipText(Theme.isDark() ? "Switch to light mode" : "Switch to dark mode");
    }

    private void signOut() {
        dispose();
        new LoginFrame().setVisible(true);
    }
}
