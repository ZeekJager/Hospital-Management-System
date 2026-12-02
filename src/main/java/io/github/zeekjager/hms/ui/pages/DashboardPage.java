package io.github.zeekjager.hms.ui.pages;

import io.github.zeekjager.hms.data.Appointment;
import io.github.zeekjager.hms.data.DashboardRepository;
import io.github.zeekjager.hms.data.DashboardRepository.Dashboard;
import io.github.zeekjager.hms.data.Role;
import io.github.zeekjager.hms.ui.Icons;
import io.github.zeekjager.hms.ui.MainFrame;
import io.github.zeekjager.hms.ui.Theme;
import io.github.zeekjager.hms.ui.components.Async;
import io.github.zeekjager.hms.ui.components.Avatar;
import io.github.zeekjager.hms.ui.components.Card;
import io.github.zeekjager.hms.ui.components.Charts;
import io.github.zeekjager.hms.ui.components.GradientPanel;
import io.github.zeekjager.hms.ui.components.Labels;
import io.github.zeekjager.hms.ui.components.Pill;
import io.github.zeekjager.hms.ui.components.ScrollPage;
import io.github.zeekjager.hms.ui.components.StatCard;
import io.github.zeekjager.hms.ui.components.Tables;
import net.miginfocom.swing.MigLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Welcome banner, KPI tiles, weekly chart, status donut, upcoming visits and specialties. */
public final class DashboardPage extends Page {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEE");
    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("EEE d MMM");

    private final DashboardRepository repository = new DashboardRepository();
    private final JLabel greeting = new JLabel();
    private final JLabel summary = new JLabel(" ");
    private final StatCard[] stats = new StatCard[4];
    private final Charts.Columns week = new Charts.Columns();
    private final Charts.Donut donut = new Charts.Donut();
    private final JPanel legend = new JPanel(new MigLayout("insets 0, wrap, fillx, gap 10", "[grow]"));
    private final JPanel upcoming = new JPanel(new MigLayout("insets 0, wrap, fillx, gap 0", "[grow,fill]"));
    private final Charts.Bars specialties = new Charts.Bars();
    private JButton bookButton;

    public DashboardPage(MainFrame app) {
        super(app, MainFrame.DASHBOARD, "Dashboard", "dashboard");
        ScrollPage body = new ScrollPage(new MigLayout("insets 0 34 34 34, fillx, wrap, gap 20", "[grow,fill]"));
        body.add(banner());

        JPanel statRow = new JPanel(new MigLayout("insets 0, gap 20, fillx",
                "[grow,fill,sg][grow,fill,sg][grow,fill,sg][grow,fill,sg]"));
        statRow.setOpaque(false);
        String[][] spec = statSpec(user.role());
        Color[] colors = {Theme.PRIMARY_BRIGHT, Theme.INDIGO, Theme.SKY, Theme.WARNING};
        if (user.role() == Role.PATIENT || user.role() == Role.DOCTOR) {
            colors = new Color[]{Theme.SKY, Theme.WARNING, Theme.SUCCESS, user.role() == Role.PATIENT ? Theme.DANGER : Theme.INDIGO};
        }
        for (int i = 0; i < 4; i++) {
            stats[i] = new StatCard(spec[i][0], spec[i][1], colors[i]);
            statRow.add(stats[i]);
        }
        body.add(statRow);

        JPanel charts = new JPanel(new MigLayout("insets 0, gap 20, fill", "[grow,fill][410!,fill]", "[fill]"));
        charts.setOpaque(false);
        Card weekCard = new Card(new MigLayout("insets 0, wrap, fillx", "[grow,fill]", "[]2[]18[]"));
        weekCard.add(Labels.heading("This week"));
        weekCard.add(Labels.muted(user.role().isStaff() ? "Appointments per day across the hospital" : "Your appointments per day"));
        weekCard.add(week, "h 230!");
        charts.add(weekCard);

        Card statusCard = new Card(new MigLayout("insets 0, fillx", "[160!][grow,fill]", "[]2[]14[]"));
        statusCard.add(Labels.heading("Appointment status"), "span, wrap");
        statusCard.add(Labels.muted("All time"), "span, wrap");
        statusCard.add(donut, "w 160!, h 160!");
        legend.setOpaque(false);
        statusCard.add(legend, "aligny center, gapleft 8, wmin 0");
        charts.add(statusCard);
        body.add(charts);

        JPanel lower = new JPanel(new MigLayout("insets 0, gap 20, fill", "[grow,fill][410!,fill]", "[fill]"));
        lower.setOpaque(false);
        Card upcomingCard = new Card(new MigLayout("insets 0, wrap, fillx", "[grow,fill]", "[]2[]12[]"));
        JPanel upHead = new JPanel(new MigLayout("insets 0, fillx", "[grow][]"));
        upHead.setOpaque(false);
        upHead.add(Labels.heading("Upcoming appointments"));
        JButton all = new JButton("View all");
        all.setFont(Theme.semibold(12.5f));
        all.setForeground(Theme.PRIMARY_BRIGHT);
        all.setIcon(Icons.get("arrow-right", 15, Theme.PRIMARY_BRIGHT));
        all.setHorizontalTextPosition(JButton.LEFT);
        all.putClientProperty("JButton.buttonType", "borderless");
        all.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        all.addActionListener(e -> app.navigate(MainFrame.APPOINTMENTS));
        upHead.add(all);
        upcomingCard.add(upHead);
        upcomingCard.add(Labels.muted("The next scheduled visits"));
        upcoming.setOpaque(false);
        upcomingCard.add(upcoming);
        lower.add(upcomingCard);

        Card specialtyCard = new Card(new MigLayout("insets 0, wrap, fillx", "[grow,fill]", "[]2[]18[]"));
        specialtyCard.add(Labels.heading("Doctors by specialty"));
        specialtyCard.add(Labels.muted("Top departments by headcount"));
        specialtyCard.add(specialties);
        lower.add(specialtyCard);
        body.add(lower);

        add(body.wrap(), BorderLayout.CENTER);
    }

    private JPanel banner() {
        GradientPanel banner = new GradientPanel(
                new MigLayout("insets 30 34 30 34, fillx", "[grow][]", "[]6[]"), 24, 0.82f);
        greeting.setFont(Theme.bold(27f));
        greeting.setForeground(Color.WHITE);
        banner.add(greeting, "wrap");
        summary.setFont(Theme.regular(14.5f));
        summary.setForeground(new Color(255, 255, 255, 215));
        banner.add(summary);

        {
            JButton book = new JButton("Book appointment", Icons.get("calendar-plus", 18, new Color(0x0F766E)));
            book.setFont(Theme.semibold(14f));
            book.setIconTextGap(8);
            book.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            book.putClientProperty("FlatLaf.style",
                    "background: #FFFFFF; foreground: #0F766E; borderWidth: 0; focusWidth: 0; arc: 14; margin: 11,18,11,18");
            book.addActionListener(e -> app.navigate(MainFrame.BOOK));
            bookButton = book;
            banner.add(book, "cell 1 0, spany 2, aligny center");
        }
        return banner;
    }

    private static String[][] statSpec(Role role) {
        return switch (role) {
            case ADMIN, RECEPTIONIST -> new String[][]{
                    {"Patients", "users"}, {"Doctors", "stethoscope"},
                    {"Today's visits", "calendar-check"}, {"Scheduled", "clock"}};
            case DOCTOR -> new String[][]{
                    {"Today's visits", "calendar-check"}, {"Scheduled", "clock"},
                    {"Completed", "check-circle"}, {"Patients seen", "users"}};
            case PATIENT -> new String[][]{
                    {"Upcoming", "calendar-check"}, {"Today", "clock"},
                    {"Completed", "check-circle"}, {"Cancelled", "x-circle"}};
        };
    }

    @Override
    public String subtitle() {
        return switch (user.role()) {
            case ADMIN -> "Everything happening at HiLCoE Medical Group today";
            case RECEPTIONIST -> "Front desk overview";
            case DOCTOR -> "Your clinic at a glance";
            case PATIENT -> "Your health visits at a glance";
        };
    }

    @Override
    public void refresh() {
        bookButton.setVisible(app.hasPage(MainFrame.BOOK));
        greeting.setText(greetingFor(LocalTime.now()) + ", " + (user.role() == Role.DOCTOR ? "Dr. " : "") + user.firstName());
        Async.run(this, () -> repository.load(user), this::render);
    }

    private static String greetingFor(LocalTime time) {
        if (time.getHour() < 12) {
            return "Good morning";
        }
        return time.getHour() < 17 ? "Good afternoon" : "Good evening";
    }

    private void render(Dashboard d) {
        long scheduled = d.status(Appointment.Status.SCHEDULED);
        switch (user.role()) {
            case ADMIN, RECEPTIONIST -> {
                stats[0].set(d.patients(), "registered patients");
                stats[1].set(d.doctors(), d.availableDoctors() + " accepting patients");
                stats[2].set(d.today(), "booked for today");
                stats[3].set(scheduled, "awaiting a visit");
                summary.setText(d.today() + " visits today · " + scheduled + " scheduled · "
                        + d.receptionists() + " receptionists on staff");
            }
            case DOCTOR -> {
                stats[0].set(d.today(), "patients to see today");
                stats[1].set(scheduled, "upcoming visits");
                stats[2].set(d.status(Appointment.Status.COMPLETED), "visits completed");
                stats[3].set(d.distinctPatients(), "different patients");
                summary.setText("You have " + plural(d.today(), "appointment") + " today and "
                        + scheduled + " scheduled in total.");
            }
            case PATIENT -> {
                stats[0].set(scheduled, "scheduled visits");
                stats[1].set(d.today(), d.today() > 0 ? "visit today" : "nothing today");
                stats[2].set(d.status(Appointment.Status.COMPLETED), "past visits");
                stats[3].set(d.status(Appointment.Status.CANCELLED), "cancelled");
                summary.setText(scheduled == 0 ? "No visits scheduled. Book one in under a minute."
                        : "You have " + plural(scheduled, "upcoming visit") + ". " + d.availableDoctors()
                        + " doctors are accepting patients.");
            }
        }

        List<Charts.Point> days = new ArrayList<>();
        int todayIndex = -1;
        int i = 0;
        for (Map.Entry<LocalDate, Long> e : d.week().entrySet()) {
            boolean today = e.getKey().equals(LocalDate.now());
            if (today) {
                todayIndex = i;
            }
            days.add(new Charts.Point(today ? "Today" : e.getKey().format(DAY), e.getValue(), Theme.PRIMARY_BRIGHT));
            i++;
        }
        week.setData(days, todayIndex);

        List<Charts.Point> status = new ArrayList<>();
        legend.removeAll();
        for (Appointment.Status s : Appointment.Status.values()) {
            status.add(new Charts.Point(s.label(), d.status(s), Pill.statusColor(s)));
            legend.add(legendRow(s.label(), d.status(s), d.totalAppointments(), Pill.statusColor(s)), "growx");
        }
        donut.setData(status, "appointments");

        List<Charts.Point> bars = new ArrayList<>();
        d.bySpecialization().forEach((name, count) -> bars.add(new Charts.Point(name, count, Theme.colorFor(name))));
        specialties.setData(bars);

        upcoming.removeAll();
        if (d.upcoming().isEmpty()) {
            upcoming.add(Tables.emptyLabel("No upcoming appointments"));
        }
        for (Appointment a : d.upcoming()) {
            upcoming.add(upcomingRow(a), "h 62!");
        }
        app.pageUpdated(this);
        revalidate();
        repaint();
    }

    private static String plural(long n, String word) {
        return n + " " + word + (n == 1 ? "" : "s");
    }

    private static JPanel legendRow(String label, long value, long total, Color color) {
        JPanel row = new JPanel(new MigLayout("insets 0, gap 8, fillx", "[][grow][]"));
        row.setOpaque(false);
        javax.swing.JComponent dot = new javax.swing.JComponent() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillRoundRect(0, (getHeight() - 10) / 2, 10, 10, 4, 4);
                g2.dispose();
            }
        };
        dot.setPreferredSize(new java.awt.Dimension(10, 10));
        row.add(dot, "w 10!, h 10!");
        row.add(Labels.body(label));
        int pct = total == 0 ? 0 : Math.round(100f * value / total);
        row.add(Labels.strong(value + "  ·  " + pct + "%", 12.5f));
        return row;
    }

    private JPanel upcomingRow(Appointment a) {
        JPanel row = new JPanel(new MigLayout("insets 8 0 8 0, gap 12, fillx", "[][grow][][]", "[]1[]"));
        row.setOpaque(false);
        String who = user.role() == Role.PATIENT ? "Dr. " + a.doctorName() : a.patientName();
        String detail = user.role() == Role.PATIENT ? a.specialization()
                : (user.role() == Role.DOCTOR ? (a.reason() == null ? "Consultation" : a.reason())
                : "Dr. " + a.doctorName() + " · " + a.specialization());
        row.add(new Avatar(who, 38), "spany 2");
        row.add(Labels.strong(who, 13.5f), "wmin 0");
        Pill date = new Pill(relative(a.date()), a.date().equals(LocalDate.now()) ? Theme.PRIMARY_BRIGHT : Theme.INDIGO).withoutDot();
        row.add(date, "spany 2, aligny center");
        JLabel time = Labels.strong(a.time().toString(), 13f);
        time.setIcon(Icons.muted("clock", 15));
        time.setIconTextGap(6);
        row.add(time, "spany 2, aligny center, wrap");
        row.add(Labels.muted(detail), "cell 1 1, wmin 0");
        return row;
    }

    static String relative(LocalDate date) {
        LocalDate today = LocalDate.now();
        if (date.equals(today)) {
            return "Today";
        }
        if (date.equals(today.plusDays(1))) {
            return "Tomorrow";
        }
        return date.format(SHORT_DATE);
    }
}
