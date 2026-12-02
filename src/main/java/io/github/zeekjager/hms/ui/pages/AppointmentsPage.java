package io.github.zeekjager.hms.ui.pages;

import com.formdev.flatlaf.FlatClientProperties;
import io.github.zeekjager.hms.data.Appointment;
import io.github.zeekjager.hms.data.Appointment.Status;
import io.github.zeekjager.hms.data.AppointmentRepository;
import io.github.zeekjager.hms.data.Role;
import io.github.zeekjager.hms.ui.Icons;
import io.github.zeekjager.hms.ui.MainFrame;
import io.github.zeekjager.hms.ui.Theme;
import io.github.zeekjager.hms.ui.components.Async;
import io.github.zeekjager.hms.ui.components.Buttons;
import io.github.zeekjager.hms.ui.components.Card;
import io.github.zeekjager.hms.ui.components.Pill;
import io.github.zeekjager.hms.ui.components.PrimaryButton;
import io.github.zeekjager.hms.ui.components.Segmented;
import io.github.zeekjager.hms.ui.components.Tables;
import io.github.zeekjager.hms.ui.components.Toast;
import net.miginfocom.swing.MigLayout;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Appointments the user may see, filterable by status, with complete / cancel actions. */
public final class AppointmentsPage extends Page {

    private static final String[] COLUMNS = {"ID", "Patient", "Doctor", "Date", "Time", "Reason", "Status"};
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEE, d MMM yyyy");

    private final AppointmentRepository repository = new AppointmentRepository();
    private List<Appointment> rows = new ArrayList<>();
    private final Model model = new Model();
    private final JTable table = new JTable(model);
    private final TableRowSorter<Model> sorter = new TableRowSorter<>(model);
    private final Segmented filter = new Segmented(List.of("All", "Scheduled", "Completed", "Cancelled"));
    private final JTextField search = new JTextField();
    private final JButton complete = Buttons.tinted("Mark completed", "check", Theme.SUCCESS);
    private final JButton cancel = Buttons.tinted("Cancel", "x", Theme.DANGER);

    public AppointmentsPage(MainFrame app) {
        super(app, MainFrame.APPOINTMENTS, switch (app.user().role()) {
            case DOCTOR -> "My schedule";
            case PATIENT -> "My appointments";
            default -> "Appointments";
        }, "calendar");

        JPanel toolbar = new JPanel(new MigLayout("insets 0 34 16 34, fillx, gap 10", "[][280!][grow][][][]"));
        toolbar.setOpaque(false);
        filter.onChange(i -> applyFilter());
        toolbar.add(filter, "h 42!");
        search.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search by name, reason or ID…");
        search.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, Icons.muted("search", 17));
        search.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                applyFilter();
            }

            public void removeUpdate(DocumentEvent e) {
                applyFilter();
            }

            public void changedUpdate(DocumentEvent e) {
                applyFilter();
            }
        });
        toolbar.add(search, "w 280!, h 42!");

        if (user.role() != Role.PATIENT) {
            complete.addActionListener(e -> change(Status.COMPLETED));
            toolbar.add(complete, "cell 3 0, h 42!");
        } else {
            cancel.setText("Cancel appointment");
        }
        cancel.addActionListener(e -> change(Status.CANCELLED));
        toolbar.add(cancel, "cell 4 0, h 42!");
        if (app.hasPage(MainFrame.BOOK)) {
            PrimaryButton book = new PrimaryButton("Book", Icons.get("calendar-plus", 17, Color.WHITE));
            book.addActionListener(e -> app.navigate(MainFrame.BOOK));
            toolbar.add(book, "cell 5 0, h 42!");
        }

        configureTable();
        Card card = new Card(new BorderLayout());
        card.setBorder(new EmptyBorder(6, 1, 9, 1));
        card.add(Tables.style(table), BorderLayout.CENTER);
        JPanel center = new JPanel(new MigLayout("insets 0 34 34 34, fill", "[grow,fill]", "[grow,fill]"));
        center.setOpaque(false);
        center.add(card);

        add(toolbar, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        updateButtons();
    }

    private void configureTable() {
        table.setRowSorter(sorter);
        sorter.setComparator(1, Comparator.comparing(a -> ((Appointment) a).patientName()));
        sorter.setComparator(2, Comparator.comparing(a -> ((Appointment) a).doctorName()));
        sorter.setSortKeys(List.of(new javax.swing.RowSorter.SortKey(3, javax.swing.SortOrder.DESCENDING)));
        var cols = table.getColumnModel();
        cols.getColumn(0).setCellRenderer(new Tables.TextRenderer(true) {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                return super.getTableCellRendererComponent(t, "#" + v, s, f, r, c);
            }
        });
        cols.getColumn(0).setMinWidth(84);
        cols.getColumn(0).setMaxWidth(96);
        cols.getColumn(1).setCellRenderer(new Tables.PersonRenderer(v -> {
            Appointment a = (Appointment) v;
            return new String[]{a.patientName(), "Patient #" + a.patientId()};
        }));
        cols.getColumn(1).setPreferredWidth(220);
        cols.getColumn(2).setCellRenderer(new Tables.PersonRenderer(v -> {
            Appointment a = (Appointment) v;
            return new String[]{"Dr. " + a.doctorName(), a.specialization()};
        }));
        cols.getColumn(2).setPreferredWidth(220);
        cols.getColumn(3).setCellRenderer(new Tables.IconTextRenderer("calendar") {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                LocalDate d = (LocalDate) v;
                String text = d.equals(LocalDate.now()) ? "Today" : d.equals(LocalDate.now().plusDays(1)) ? "Tomorrow" : d.format(DATE);
                return super.getTableCellRendererComponent(t, text, s, f, r, c);
            }
        });
        cols.getColumn(3).setPreferredWidth(170);
        cols.getColumn(4).setCellRenderer(new Tables.IconTextRenderer("clock"));
        cols.getColumn(4).setPreferredWidth(90);
        cols.getColumn(5).setCellRenderer(new Tables.TextRenderer(true));
        cols.getColumn(5).setPreferredWidth(200);
        cols.getColumn(6).setCellRenderer(new Tables.PillRenderer(v -> {
            Status s = (Status) v;
            return new Object[]{s.label(), Pill.statusColor(s)};
        }));
        cols.getColumn(6).setPreferredWidth(130);
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
    }

    @Override
    public String subtitle() {
        long scheduled = rows.stream().filter(a -> a.status() == Status.SCHEDULED).count();
        long today = rows.stream().filter(a -> a.date().equals(LocalDate.now()) && a.status() != Status.CANCELLED).count();
        return rows.size() + " appointments · " + scheduled + " scheduled · " + today + " today";
    }

    @Override
    public void refresh() {
        Async.run(this, () -> repository.visibleTo(user), loaded -> {
            rows = loaded;
            model.fireTableDataChanged();
            String[] labels = {"All", "Scheduled", "Completed", "Cancelled"};
            filter.setLabel(0, labels[0] + "  " + rows.size());
            for (Status s : Status.values()) {
                long n = rows.stream().filter(a -> a.status() == s).count();
                filter.setLabel(s.ordinal() + 1, labels[s.ordinal() + 1] + "  " + n);
            }
            applyFilter();
            app.pageUpdated(this);
        });
    }

    private void applyFilter() {
        String query = search.getText().trim().toLowerCase();
        int segment = filter.selected();
        sorter.setRowFilter(new RowFilter<>() {
            @Override
            public boolean include(Entry<? extends Model, ? extends Integer> entry) {
                Appointment a = rows.get(entry.getIdentifier());
                if (segment > 0 && a.status() != Status.values()[segment - 1]) {
                    return false;
                }
                if (query.isEmpty()) {
                    return true;
                }
                String haystack = (a.id() + " " + a.patientName() + " " + a.doctorName() + " " + a.specialization()
                        + " " + (a.reason() == null ? "" : a.reason())).toLowerCase();
                return haystack.contains(query);
            }
        });
        updateButtons();
    }

    private Optional<Appointment> selected() {
        int view = table.getSelectedRow();
        return view < 0 ? Optional.empty() : Optional.of(rows.get(table.convertRowIndexToModel(view)));
    }

    private void updateButtons() {
        boolean scheduled = selected().map(a -> a.status() == Status.SCHEDULED).orElse(false);
        complete.setEnabled(scheduled);
        cancel.setEnabled(scheduled);
    }

    private void change(Status status) {
        selected().ifPresent(a -> {
            if (status == Status.CANCELLED) {
                int answer = JOptionPane.showConfirmDialog(this,
                        "Cancel " + a.patientName() + "'s appointment with Dr. " + a.doctorName() + " on "
                                + a.date().format(DATE) + " at " + a.time() + "?",
                        "Cancel appointment", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (answer != JOptionPane.YES_OPTION) {
                    return;
                }
            }
            Async.run(this, () -> {
                repository.setStatus(user, a.id(), status);
                return null;
            }, ignored -> {
                Toast.show(this, "Appointment #" + a.id() + " marked " + status.label().toLowerCase(), Toast.Kind.SUCCESS);
                refresh();
            });
        });
    }

    private final class Model extends AbstractTableModel {
        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return switch (column) {
                case 0 -> Long.class;
                case 3 -> LocalDate.class;
                case 4 -> LocalTime.class;
                default -> Object.class;
            };
        }

        @Override
        public Object getValueAt(int row, int column) {
            Appointment a = rows.get(row);
            return switch (column) {
                case 0 -> a.id();
                case 1, 2 -> a;
                case 3 -> a.date();
                case 4 -> a.time();
                case 5 -> a.reason();
                default -> a.status();
            };
        }
    }
}
