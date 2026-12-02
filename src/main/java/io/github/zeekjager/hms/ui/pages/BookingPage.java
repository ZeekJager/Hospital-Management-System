package io.github.zeekjager.hms.ui.pages;

import com.formdev.flatlaf.FlatClientProperties;
import io.github.zeekjager.hms.data.AppointmentRepository;
import io.github.zeekjager.hms.data.EntityRepository;
import io.github.zeekjager.hms.data.EntityType;
import io.github.zeekjager.hms.data.Field;
import io.github.zeekjager.hms.data.Role;
import io.github.zeekjager.hms.ui.Icons;
import io.github.zeekjager.hms.ui.MainFrame;
import io.github.zeekjager.hms.ui.Theme;
import io.github.zeekjager.hms.ui.components.Async;
import io.github.zeekjager.hms.ui.components.Avatar;
import io.github.zeekjager.hms.ui.components.Card;
import io.github.zeekjager.hms.ui.components.Labels;
import io.github.zeekjager.hms.ui.components.PrimaryButton;
import io.github.zeekjager.hms.ui.components.ScrollPage;
import io.github.zeekjager.hms.ui.components.Tables;
import io.github.zeekjager.hms.ui.components.Toast;
import net.miginfocom.swing.MigLayout;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Four-step booking: patient, specialty and doctor, day and slot, reason; with a live summary. */
public final class BookingPage extends Page {

    private static final DateTimeFormatter LONG_DATE = DateTimeFormatter.ofPattern("EEEE, d MMMM");
    private static final DateTimeFormatter WEEKDAY = DateTimeFormatter.ofPattern("EEE");
    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MMM");
    private static final int DAYS_AHEAD = 10;

    private final AppointmentRepository appointments = new AppointmentRepository();
    private final EntityRepository doctorsRepo = new EntityRepository(EntityType.DOCTOR);
    private final EntityRepository patientsRepo = new EntityRepository(EntityType.PATIENT);

    private final JComboBox<Map<String, Object>> patientBox = new JComboBox<>();
    private final JComboBox<String> specialtyBox = new JComboBox<>(Field.SPECIALIZATIONS.toArray(new String[0]));
    private final JPanel doctorGrid = new JPanel(new MigLayout("insets 0, wrap 2, gap 10, fillx", "[grow,fill,sg][grow,fill,sg]"));
    private final JPanel dayRow = new JPanel(new MigLayout("insets 0, gap 8"));
    private final JPanel slotGrid = new JPanel(new MigLayout("insets 0, wrap 8, gap 8", "[fill,sg]"));
    private final JTextArea reason = new JTextArea(3, 20);

    private final JLabel sumPatient = Labels.strong("—", 13.5f);
    private final JLabel sumDoctor = Labels.strong("—", 13.5f);
    private final JLabel sumSpecialty = Labels.strong("—", 13.5f);
    private final JLabel sumDate = Labels.strong("—", 13.5f);
    private final JLabel sumTime = Labels.strong("—", 13.5f);
    private final PrimaryButton confirm = new PrimaryButton("Confirm booking", Icons.get("check", 18, Color.WHITE));

    private List<Map<String, Object>> doctors = new ArrayList<>();
    private Map<String, Object> patient;
    private Map<String, Object> doctor;
    private LocalDate day = LocalDate.now();
    private LocalTime slot;
    private boolean loading;

    public BookingPage(MainFrame app) {
        super(app, MainFrame.BOOK, "Book appointment", "calendar-plus");
        ScrollPage body = new ScrollPage(new MigLayout("insets 0 34 34 34, fillx, gap 20", "[grow,fill][350!,fill]", "[top]"));

        Card form = new Card(new MigLayout("insets 4 6 4 6, wrap, fillx, gap 0", "[grow,fill]"));
        form.add(step(1, "Patient", "Who is the appointment for?"), "gapbottom 12");
        if (user.role() == Role.PATIENT) {
            JPanel me = new JPanel(new MigLayout("insets 0, gap 12", "[][grow]", "[]0[]"));
            me.setOpaque(false);
            me.add(new Avatar(user.name(), 40), "spany 2");
            me.add(Labels.strong(user.name(), 14f), "wrap");
            me.add(Labels.muted("Booking for yourself"));
            form.add(me, "gapbottom 26");
        } else {
            patientBox.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean sel, boolean focus) {
                    super.getListCellRendererComponent(list, value, index, sel, focus);
                    if (value instanceof Map<?, ?> p) {
                        setText(p.get("name") + "   ·   @" + p.get("username"));
                    } else if (index < 0) {
                        setText("Select a patient…");
                        setForeground(Theme.muted());
                    }
                    return this;
                }
            });
            patientBox.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Select a patient…");
            patientBox.setMaximumRowCount(12);
            patientBox.addActionListener(e -> {
                if (loading) {
                    return;
                }
                @SuppressWarnings("unchecked")
                Map<String, Object> chosen = (Map<String, Object>) patientBox.getSelectedItem();
                patient = chosen;
                if (chosen != null && chosen.get("needed_specialization") != null) {
                    specialtyBox.setSelectedItem(chosen.get("needed_specialization"));
                }
                updateSummary();
            });
            form.add(patientBox, "h 42!, gapbottom 26");
        }

        form.add(step(2, "Specialty & doctor", "Only doctors accepting patients are shown"), "gapbottom 12");
        specialtyBox.addActionListener(e -> {
            doctor = firstDoctorIn((String) specialtyBox.getSelectedItem());
            slot = null;
            renderDoctors();
            loadSlots();
            updateSummary();
        });
        form.add(specialtyBox, "h 42!, gapbottom 12");
        doctorGrid.setOpaque(false);
        form.add(doctorGrid, "gapbottom 26");

        form.add(step(3, "Day & time", "Half-hour slots between 09:00 and 17:00"), "gapbottom 12");
        dayRow.setOpaque(false);
        form.add(dayRow, "gapbottom 14");
        slotGrid.setOpaque(false);
        form.add(slotGrid, "gapbottom 26");

        form.add(step(4, "Reason for visit", "Optional, helps the doctor prepare"), "gapbottom 12");
        reason.setLineWrap(true);
        reason.setWrapStyleWord(true);
        reason.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "e.g. Follow-up on blood pressure");
        JScrollPane reasonScroll = new JScrollPane(reason);
        form.add(reasonScroll, "h 80!");

        body.add(form);
        body.add(summary(), "aligny top");
        add(body.wrap(), BorderLayout.CENTER);
    }

    private JComponent summary() {
        Card card = new Card(new MigLayout("insets 4 6 4 6, wrap, fillx, gap 0", "[grow,fill]"));
        card.add(Labels.heading("Booking summary"), "gapbottom 2");
        card.add(Labels.muted("Check the details, then confirm."), "gapbottom 18");
        card.add(summaryRow("user", "Patient", sumPatient));
        card.add(summaryRow("stethoscope", "Doctor", sumDoctor));
        card.add(summaryRow("activity", "Specialty", sumSpecialty));
        card.add(summaryRow("calendar", "Date", sumDate));
        card.add(summaryRow("clock", "Time", sumTime), "gapbottom 20");
        confirm.setFont(Theme.semibold(14.5f));
        confirm.addActionListener(e -> book());
        card.add(confirm, "h 48!, gapbottom 12");
        JLabel note = Labels.muted("<html>The slot is checked again inside a database transaction when you confirm, "
                + "so two people can't book the same time.</html>", 12f);
        note.setIcon(Icons.muted("info", 15));
        note.setIconTextGap(8);
        note.setVerticalTextPosition(JLabel.TOP);
        card.add(note, "wmin 0");
        return card;
    }

    private static JPanel summaryRow(String icon, String label, JLabel value) {
        JPanel row = new JPanel(new MigLayout("insets 10 0 10 0, gap 12, fillx", "[][grow][]")) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Theme.border());
                g.fillRect(0, getHeight() - 1, getWidth(), 1);
            }
        };
        row.setOpaque(false);
        row.add(new JLabel(Icons.muted(icon, 17)));
        row.add(Labels.muted(label, 13f));
        row.add(value, "wmin 0");
        return row;
    }

    private static JComponent step(int number, String title, String hint) {
        JPanel p = new JPanel(new MigLayout("insets 0, gap 12", "[][grow]", "[]0[]"));
        p.setOpaque(false);
        JComponent badge = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(Theme.alpha(Theme.PRIMARY_BRIGHT, Theme.isDark() ? 50 : 30));
                g2.fillOval(0, 0, 30, 30);
                g2.setColor(Theme.isDark() ? Theme.PRIMARY_BRIGHT : Theme.PRIMARY);
                g2.setFont(Theme.bold(13f));
                FontMetrics fm = g2.getFontMetrics();
                String s = String.valueOf(number);
                g2.drawString(s, (30 - fm.stringWidth(s)) / 2, (30 - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        badge.setPreferredSize(new Dimension(30, 30));
        p.add(badge, "spany 2, aligny center");
        p.add(Labels.heading(title), "wrap");
        p.add(Labels.muted(hint));
        return p;
    }

    @Override
    public String subtitle() {
        return "Pick a doctor and a free slot. Booked times are greyed out.";
    }

    @Override
    public void refresh() {
        Async.run(this, () -> new Object[]{doctorsRepo.findAll(),
                user.role() == Role.PATIENT ? patientsRepo.findById(user.id()).orElse(null) : patientsRepo.findAll()}, data -> {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> docs = (List<Map<String, Object>>) data[0];
            doctors = docs;
            loading = true;
            if (user.role() == Role.PATIENT) {
                @SuppressWarnings("unchecked")
                Map<String, Object> me = (Map<String, Object>) data[1];
                patient = me;
                if (me != null && me.get("needed_specialization") != null && doctor == null) {
                    specialtyBox.setSelectedItem(me.get("needed_specialization"));
                }
            } else {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> patients = (List<Map<String, Object>>) data[1];
                Object previous = patient == null ? null : patient.get("id");
                patientBox.removeAllItems();
                patients.forEach(patientBox::addItem);
                patientBox.setSelectedIndex(-1);
                patient = null;
                for (Map<String, Object> p : patients) {
                    if (Objects.equals(p.get("id"), previous)) {
                        patientBox.setSelectedItem(p);
                        patient = p;
                    }
                }
            }
            loading = false;
            if (doctor == null) {
                doctor = firstDoctorIn((String) specialtyBox.getSelectedItem());
            }
            renderDoctors();
            renderDays();
            loadSlots();
            updateSummary();
        });
    }

    /** Preselects the first doctor accepting patients in a specialty, so free slots show at once. */
    private Map<String, Object> firstDoctorIn(String specialty) {
        return doctors.stream()
                .filter(d -> Boolean.TRUE.equals(d.get("available")) && Objects.equals(d.get("specialization"), specialty))
                .findFirst().orElse(null);
    }

    private void renderDoctors() {
        doctorGrid.removeAll();
        String specialty = (String) specialtyBox.getSelectedItem();
        List<Map<String, Object>> matching = doctors.stream()
                .filter(d -> Boolean.TRUE.equals(d.get("available")) && Objects.equals(d.get("specialization"), specialty))
                .toList();
        if (matching.isEmpty()) {
            doctorGrid.add(Tables.emptyLabel("No " + specialty + " doctors are accepting patients right now."), "span 2, growx");
        }
        for (Map<String, Object> d : matching) {
            Option option = new Option(() -> {
                doctor = d;
                slot = null;
                renderDoctors();
                loadSlots();
                updateSummary();
            });
            option.setLayout(new MigLayout("insets 12, gap 12", "[][grow]", "[]0[]"));
            option.add(new Avatar(String.valueOf(d.get("name")), 40), "spany 2");
            option.add(Labels.strong("Dr. " + d.get("name"), 13.5f), "wrap, wmin 0");
            option.add(Labels.muted("Room " + d.get("clinic_no") + " · " + d.get("specialization"), 12f), "wmin 0");
            option.setSelected(doctor != null && Objects.equals(doctor.get("id"), d.get("id")));
            doctorGrid.add(option, "h 66!");
        }
        doctorGrid.revalidate();
        doctorGrid.repaint();
    }

    private void renderDays() {
        dayRow.removeAll();
        for (int i = 0; i < DAYS_AHEAD; i++) {
            LocalDate d = LocalDate.now().plusDays(i);
            Option option = new Option(() -> {
                day = d;
                slot = null;
                renderDays();
                loadSlots();
                updateSummary();
            });
            option.setLayout(new MigLayout("insets 8 0 8 0, wrap, gap 0, fillx", "[center,grow]"));
            option.add(Labels.muted(i == 0 ? "Today" : d.format(WEEKDAY), 11.5f));
            option.add(Labels.title(String.valueOf(d.getDayOfMonth()), 18f));
            option.add(Labels.muted(d.format(MONTH), 11.5f));
            option.setSelected(d.equals(day));
            dayRow.add(option, "w 58!, h 76!");
        }
        dayRow.revalidate();
        dayRow.repaint();
    }

    private void loadSlots() {
        if (doctor == null) {
            renderSlots(Set.of());
            return;
        }
        long doctorId = ((Number) doctor.get("id")).longValue();
        LocalDate date = day;
        Async.run(this, () -> appointments.takenSlots(doctorId, date), this::renderSlots);
    }

    private void renderSlots(Set<LocalTime> taken) {
        slotGrid.removeAll();
        LocalDateTime now = LocalDateTime.now();
        for (LocalTime t : AppointmentRepository.SLOTS) {
            boolean past = !LocalDateTime.of(day, t).isAfter(now);
            boolean free = doctor != null && !taken.contains(t) && !past;
            Option option = new Option(() -> {
                slot = t;
                renderSlots(taken);
                updateSummary();
            });
            option.setLayout(new MigLayout("insets 0, fill", "[center]", "[center]"));
            JLabel label = Labels.themed(t.toString(), Theme.semibold(12.5f),
                    () -> free ? Theme.text() : Theme.alpha(Theme.muted(), 120));
            option.add(label);
            option.setEnabled(free);
            option.setToolTipText(doctor == null ? "Choose a doctor first" : taken.contains(t) ? "Already booked" : past ? "In the past" : null);
            option.setSelected(free && t.equals(slot));
            slotGrid.add(option, "h 38!, w 64!");
        }
        slotGrid.revalidate();
        slotGrid.repaint();
    }

    private void updateSummary() {
        sumPatient.setText(patient == null ? "—" : String.valueOf(patient.get("name")));
        sumDoctor.setText(doctor == null ? "—" : "Dr. " + doctor.get("name"));
        sumSpecialty.setText(String.valueOf(specialtyBox.getSelectedItem()));
        sumDate.setText(day.format(LONG_DATE));
        sumTime.setText(slot == null ? "—" : slot.toString());
        confirm.setEnabled(patient != null && doctor != null && slot != null);
    }

    private void book() {
        long patientId = ((Number) patient.get("id")).longValue();
        long doctorId = ((Number) doctor.get("id")).longValue();
        String doctorName = "Dr. " + doctor.get("name");
        String patientName = String.valueOf(patient.get("name"));
        LocalDate date = day;
        LocalTime time = slot;
        confirm.setEnabled(false);
        Async.run(this, () -> appointments.book(patientId, doctorId, date, time, reason.getText()), id -> {
            Toast.show(this, "Booked " + patientName + " with " + doctorName + " on "
                    + date.format(LONG_DATE) + " at " + time + " (#" + id + ")", Toast.Kind.SUCCESS);
            slot = null;
            reason.setText("");
            app.navigate(MainFrame.APPOINTMENTS);
        }, () -> {
            loadSlots();
            updateSummary();
        });
    }

    /** A selectable rounded tile used for doctors, days and time slots. */
    private static final class Option extends JPanel {
        private boolean selected;
        private boolean hover;

        Option(Runnable onSelect) {
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (isEnabled()) {
                        onSelect.run();
                    }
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
        public void setEnabled(boolean enabled) {
            super.setEnabled(enabled);
            setCursor(Cursor.getPredefinedCursor(enabled ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (selected) {
                g2.setColor(Theme.alpha(Theme.PRIMARY_BRIGHT, Theme.isDark() ? 45 : 24));
                g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
                g2.setColor(Theme.PRIMARY_BRIGHT);
                g2.setStroke(new java.awt.BasicStroke(1.6f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 14, 14);
            } else if (!isEnabled()) {
                g2.setColor(Theme.subtle());
                g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
            } else {
                g2.setColor(hover ? Theme.subtle() : Theme.card());
                g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
                g2.setColor(hover ? Theme.alpha(Theme.PRIMARY_BRIGHT, 140) : Theme.border());
                g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
            }
            g2.dispose();
        }
    }
}
