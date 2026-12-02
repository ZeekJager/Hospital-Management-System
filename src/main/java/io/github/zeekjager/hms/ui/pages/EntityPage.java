package io.github.zeekjager.hms.ui.pages;

import com.formdev.flatlaf.FlatClientProperties;
import io.github.zeekjager.hms.data.EntityRepository;
import io.github.zeekjager.hms.data.EntityType;
import io.github.zeekjager.hms.data.Field;
import io.github.zeekjager.hms.ui.Icons;
import io.github.zeekjager.hms.ui.MainFrame;
import io.github.zeekjager.hms.ui.Theme;
import io.github.zeekjager.hms.ui.components.Async;
import io.github.zeekjager.hms.ui.components.Buttons;
import io.github.zeekjager.hms.ui.components.Card;
import io.github.zeekjager.hms.ui.components.Labels;
import io.github.zeekjager.hms.ui.components.PrimaryButton;
import io.github.zeekjager.hms.ui.components.Tables;
import io.github.zeekjager.hms.ui.components.Toast;
import net.miginfocom.swing.MigLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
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
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** A searchable, sortable list of doctors, patients or receptionists with add / edit / delete. */
public final class EntityPage extends Page {

    private final EntityType type;
    private final EntityRepository repository;
    private final boolean editable;
    private final List<Field> columns;
    private final Model model = new Model();
    private final JTable table;
    private final TableRowSorter<Model> sorter;
    private final JTextField search = new JTextField();
    private final JLabel count = Labels.muted("", 13f);
    private final JButton edit;
    private final JButton delete;
    private List<Map<String, Object>> rows = new ArrayList<>();

    public EntityPage(MainFrame app, EntityType type, boolean editable) {
        super(app, type.table(), type.plural(), type.icon());
        this.type = type;
        this.repository = new EntityRepository(type);
        this.editable = editable;
        this.columns = type.listedFields();
        this.table = new JTable(model);
        this.sorter = new TableRowSorter<>(model);

        JPanel toolbar = new JPanel(new MigLayout("insets 0 34 16 34, fillx, gap 10", "[320!][grow][][][]"));
        toolbar.setOpaque(false);
        search.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search " + type.plural().toLowerCase() + "…");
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
        toolbar.add(search, "w 320!, h 42!");
        toolbar.add(count, "gapleft 6");

        if (editable) {
            edit = Buttons.secondary("Edit", "pencil");
            edit.addActionListener(e -> editSelected());
            delete = Buttons.tinted("Delete", "trash", Theme.DANGER);
            delete.addActionListener(e -> deleteSelected());
            toolbar.add(edit, "h 42!");
            toolbar.add(delete, "h 42!");
            PrimaryButton add = new PrimaryButton("Add " + type.singular().toLowerCase(), Icons.get("plus", 17, Color.WHITE));
            add.addActionListener(e -> openForm(null));
            toolbar.add(add, "h 42!");
        } else {
            edit = Buttons.secondary("View details", "eye");
            edit.addActionListener(e -> editSelected());
            delete = null;
            toolbar.add(edit, "h 42!, cell 4 0");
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
        sorter.setComparator(0, Comparator.comparing(v -> String.valueOf(((Map<?, ?>) v).get("name"))));
        table.getColumnModel().getColumn(0).setCellRenderer(new Tables.PersonRenderer(v -> {
            Map<?, ?> row = (Map<?, ?>) v;
            return new String[]{display(row.get("name")), "@" + row.get("username")};
        }));
        table.getColumnModel().getColumn(0).setPreferredWidth(260);
        for (int i = 1; i < columns.size(); i++) {
            Field f = columns.get(i);
            var column = table.getColumnModel().getColumn(i);
            switch (f.kind()) {
                case YES_NO -> column.setCellRenderer(new Tables.PillRenderer(v -> Boolean.TRUE.equals(v)
                        ? new Object[]{"Available", Theme.SUCCESS} : new Object[]{"Away", new Color(0x94A3B8)}));
                case CHOICE -> {
                    if (f.options() == Field.SPECIALIZATIONS) {
                        column.setCellRenderer(new Tables.PillRenderer(v -> new Object[]{
                                v == null ? "—" : v.toString(), Theme.colorFor(String.valueOf(v))}));
                        column.setPreferredWidth(170);
                    }
                }
                case PHONE -> {
                    column.setCellRenderer(new Tables.IconTextRenderer("phone"));
                    column.setPreferredWidth(180);
                    column.setMinWidth(160);
                }
                case EMAIL -> {
                    column.setCellRenderer(new Tables.TextRenderer(true));
                    column.setPreferredWidth(220);
                }
                default -> { }
            }
        }
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    editSelected();
                }
            }
        });
    }

    private String display(Object name) {
        return type == EntityType.DOCTOR ? "Dr. " + name : String.valueOf(name);
    }

    @Override
    public String subtitle() {
        String noun = type.plural().toLowerCase();
        if (type == EntityType.DOCTOR) {
            long available = rows.stream().filter(r -> Boolean.TRUE.equals(r.get("available"))).count();
            return rows.size() + " " + noun + " on staff · " + available + " accepting patients";
        }
        return rows.size() + " " + noun + " on record" + (editable ? " · double-click a row to edit" : "");
    }

    @Override
    public void refresh() {
        Async.run(this, repository::findAll, loaded -> {
            rows = loaded;
            model.fireTableDataChanged();
            applyFilter();
            app.pageUpdated(this);
        });
    }

    private void applyFilter() {
        String query = search.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(new RowFilter<>() {
                @Override
                public boolean include(Entry<? extends Model, ? extends Integer> entry) {
                    Map<String, Object> row = rows.get(entry.getIdentifier());
                    return row.values().stream().anyMatch(v -> v != null && v.toString().toLowerCase().contains(query));
                }
            });
        }
        int shown = table.getRowCount();
        count.setText(shown == rows.size() ? rows.size() + " total" : shown + " of " + rows.size());
        updateButtons();
    }

    private void updateButtons() {
        boolean selected = table.getSelectedRow() >= 0;
        edit.setEnabled(selected);
        if (delete != null) {
            delete.setEnabled(selected);
        }
    }

    private Optional<Map<String, Object>> selected() {
        int view = table.getSelectedRow();
        return view < 0 ? Optional.empty() : Optional.of(rows.get(table.convertRowIndexToModel(view)));
    }

    private void editSelected() {
        selected().ifPresent(this::openForm);
    }

    private void openForm(Map<String, Object> existing) {
        boolean changed = EntityFormDialog.open(this, repository, existing, !editable);
        if (changed) {
            Toast.show(this, type.singular() + (existing == null ? " added" : " updated"), Toast.Kind.SUCCESS);
            refresh();
        }
    }

    private void deleteSelected() {
        selected().ifPresent(row -> {
            String name = display(row.get("name"));
            String extra = type == EntityType.RECEPTIONIST ? "" : "\nTheir appointments will be removed too.";
            int answer = JOptionPane.showConfirmDialog(this,
                    "Delete " + name + "? This can't be undone." + extra,
                    "Delete " + type.singular().toLowerCase(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer == JOptionPane.OK_OPTION) {
                long id = ((Number) row.get("id")).longValue();
                Async.run(this, () -> {
                    repository.delete(id);
                    return null;
                }, ignored -> {
                    Toast.show(this, name + " was deleted", Toast.Kind.SUCCESS);
                    refresh();
                });
            }
        });
    }

    private final class Model extends AbstractTableModel {
        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return columns.size();
        }

        @Override
        public String getColumnName(int column) {
            return columns.get(column).label();
        }

        @Override
        public Class<?> getColumnClass(int column) {
            Field f = columns.get(column);
            return switch (f.kind()) {
                case AGE -> Integer.class;
                case DATE -> LocalDate.class;
                case YES_NO -> Boolean.class;
                default -> Object.class;
            };
        }

        @Override
        public Object getValueAt(int row, int column) {
            Map<String, Object> r = rows.get(row);
            Field f = columns.get(column);
            if (column == 0) {
                return r;
            }
            if (f.kind() == Field.Kind.AGE) {
                return r.get("dob") instanceof LocalDate dob ? Period.between(dob, LocalDate.now()).getYears() : null;
            }
            return r.get(f.column());
        }
    }
}
