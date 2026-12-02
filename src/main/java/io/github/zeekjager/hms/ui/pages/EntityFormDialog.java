package io.github.zeekjager.hms.ui.pages;

import com.formdev.flatlaf.FlatClientProperties;
import io.github.zeekjager.hms.data.DataException;
import io.github.zeekjager.hms.data.EntityRepository;
import io.github.zeekjager.hms.data.EntityType;
import io.github.zeekjager.hms.data.Field;
import io.github.zeekjager.hms.data.Validators;
import io.github.zeekjager.hms.ui.Icons;
import io.github.zeekjager.hms.ui.Theme;
import io.github.zeekjager.hms.ui.components.Async;
import io.github.zeekjager.hms.ui.components.Avatar;
import io.github.zeekjager.hms.ui.components.Buttons;
import io.github.zeekjager.hms.ui.components.Labels;
import io.github.zeekjager.hms.ui.components.PrimaryButton;
import io.github.zeekjager.hms.ui.components.ScrollPage;
import io.github.zeekjager.hms.ui.components.Toast;
import net.miginfocom.swing.MigLayout;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Window;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** A form generated from an {@link EntityType}'s fields, used to add, edit or view a record. */
final class EntityFormDialog extends JDialog {

    private final EntityRepository repository;
    private final Map<String, Object> existing;
    private final Map<Field, JComponent> inputs = new LinkedHashMap<>();
    private final Map<Field, JLabel> errors = new HashMap<>();
    private final PrimaryButton save = new PrimaryButton("Save");
    private boolean saved;

    private EntityFormDialog(Window owner, EntityRepository repository, Map<String, Object> existing, boolean readOnly) {
        super(owner, ModalityType.APPLICATION_MODAL);
        this.repository = repository;
        this.existing = existing;
        EntityType type = repository.type();
        String heading = existing == null ? "Add " + type.singular().toLowerCase()
                : (type == EntityType.DOCTOR ? "Dr. " : "") + existing.get("name");
        setTitle(existing == null ? heading : (readOnly ? "" : "Edit ") + type.singular().toLowerCase() + " · " + existing.get("name"));

        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Theme.card());
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        JPanel head = new JPanel(new MigLayout("insets 22 26 14 26, gap 14", "[][grow]", "[]2[]"));
        head.setOpaque(false);
        if (existing == null) {
            JLabel icon = new JLabel(Icons.get(type.icon(), 26, Theme.PRIMARY_BRIGHT));
            head.add(icon, "spany 2");
        } else {
            head.add(new Avatar(String.valueOf(existing.get("name")), 48), "spany 2");
        }
        head.add(Labels.title(heading, 20f), "wrap");
        head.add(Labels.muted(readOnly ? type.singular() + " details"
                : existing == null ? "Fields marked * are required." : "Update the details and save.", 13f));
        root.add(head, BorderLayout.NORTH);

        ScrollPage body = new ScrollPage(new MigLayout("insets 6 26 10 26, wrap 2, fillx, gap 18 4",
                "[grow,fill,sg][grow,fill,sg]"));
        for (Field field : type.fields()) {
            if (!field.persisted()) {
                continue;
            }
            if (readOnly && field.kind() == Field.Kind.PASSWORD) {
                continue;
            }
            JComponent input = input(field, existing == null ? null : existing.get(field.column()));
            input.setEnabled(!readOnly);
            inputs.put(field, input);

            JPanel cell = new JPanel(new MigLayout("insets 0, wrap, fillx, gap 6", "[grow,fill]"));
            cell.setOpaque(false);
            boolean required = field.required() && !(field.kind() == Field.Kind.PASSWORD && existing != null);
            cell.add(Labels.field(field.label() + (required && !readOnly ? " *" : "")));
            cell.add(field.kind() == Field.Kind.AREA ? scroll(input) : input, field.kind() == Field.Kind.AREA ? "h 74!" : "h 40!");
            JLabel error = Labels.themed(" ", Theme.regular(11.5f), () -> Theme.DANGER);
            errors.put(field, error);
            cell.add(error);
            body.add(cell, field.kind() == Field.Kind.AREA ? "span 2" : "");
        }
        root.add(body.wrap(), BorderLayout.CENTER);

        JPanel foot = new JPanel(new MigLayout("insets 14 26 22 26, fillx, gap 10", "[grow][][]"));
        foot.setOpaque(false);
        JButton cancel = Buttons.secondary(readOnly ? "Close" : "Cancel", null);
        cancel.addActionListener(e -> dispose());
        foot.add(cancel, "cell 1 0, h 42!");
        if (!readOnly) {
            save.setIcon(Icons.get("check", 17, Color.WHITE));
            save.addActionListener(e -> save());
            foot.add(save, "cell 2 0, h 42!");
            getRootPane().setDefaultButton(save);
        }
        root.add(foot, BorderLayout.SOUTH);

        setContentPane(root);
        setSize(760, 720);
        setLocationRelativeTo(owner);
    }

    /** Shows the dialog and returns true if a record was saved. */
    static boolean open(Component parent, EntityRepository repository, Map<String, Object> existing, boolean readOnly) {
        EntityFormDialog dialog = new EntityFormDialog(SwingUtilities.getWindowAncestor(parent), repository, existing, readOnly);
        dialog.setVisible(true);
        return dialog.saved;
    }

    private JComponent input(Field field, Object value) {
        String text = value == null ? "" : value.toString();
        switch (field.kind()) {
            case PASSWORD -> {
                JPasswordField p = new JPasswordField();
                p.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
                p.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT,
                        existing == null ? "At least 6 characters" : "Leave blank to keep the current password");
                return p;
            }
            case CHOICE -> {
                JComboBox<String> box = new JComboBox<>(field.options().toArray(new String[0]));
                box.setSelectedItem(value == null ? null : text);
                if (value == null) {
                    box.setSelectedIndex(-1);
                }
                box.setRenderer(new javax.swing.DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(javax.swing.JList<?> list, Object v, int index,
                                                                  boolean selected, boolean focus) {
                        super.getListCellRendererComponent(list, v == null ? "Select…" : v, index, selected, focus);
                        if (v == null) {
                            setForeground(Theme.muted());
                        }
                        return this;
                    }
                });
                return box;
            }
            case YES_NO -> {
                JCheckBox box = new JCheckBox("Accepting new patients");
                box.setSelected(value == null || Boolean.TRUE.equals(value));
                box.setOpaque(false);
                return box;
            }
            case AREA -> {
                JTextArea area = new JTextArea(text, 3, 20);
                area.setLineWrap(true);
                area.setWrapStyleWord(true);
                return area;
            }
            default -> {
                JTextField f = new JTextField(text);
                switch (field.kind()) {
                    case DATE -> {
                        f.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "YYYY-MM-DD");
                        f.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, Icons.muted("calendar", 16));
                    }
                    case EMAIL -> {
                        f.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "name@example.com");
                        f.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, Icons.muted("mail", 16));
                    }
                    case PHONE -> {
                        f.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "+251 9…");
                        f.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, Icons.muted("phone", 16));
                    }
                    case USERNAME -> f.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, Icons.muted("user", 16));
                    default -> { }
                }
                return f;
            }
        }
    }

    private static JScrollPane scroll(JComponent area) {
        JScrollPane scroll = new JScrollPane(area);
        return scroll;
    }

    private static Object valueOf(Field field, JComponent input) {
        if (input instanceof JPasswordField p) {
            return new String(p.getPassword());
        } else if (input instanceof JTextField t) {
            return t.getText().trim();
        } else if (input instanceof JTextArea a) {
            return a.getText().trim();
        } else if (input instanceof JComboBox<?> c) {
            return c.getSelectedItem() == null ? "" : c.getSelectedItem().toString();
        } else if (input instanceof JCheckBox b) {
            return b.isSelected();
        }
        throw new IllegalStateException("Unsupported input for " + field.column());
    }

    private void save() {
        Map<String, Object> values = new HashMap<>();
        boolean valid = true;
        for (Map.Entry<Field, JComponent> e : inputs.entrySet()) {
            Field field = e.getKey();
            Object value = valueOf(field, e.getValue());
            values.put(field.column(), value);
            String error = validate(field, value);
            showError(field, error);
            valid &= error == null;
        }
        if (!valid) {
            Toast.show(this, "Please fix the highlighted fields.", Toast.Kind.ERROR);
            return;
        }
        save.setEnabled(false);
        Long id = existing == null ? null : ((Number) existing.get("id")).longValue();
        String username = String.valueOf(values.get("username"));
        Async.run(this, () -> {
            if (repository.usernameTaken(username, id)) {
                throw new DataException("The username \"" + username + "\" is already taken.");
            }
            if (id == null) {
                repository.insert(values);
            } else {
                repository.update(id, values);
            }
            return true;
        }, ok -> {
            saved = true;
            dispose();
        }, () -> save.setEnabled(true));
    }

    private String validate(Field field, Object value) {
        if (value instanceof Boolean) {
            return null;
        }
        String text = (String) value;
        boolean editingPassword = field.kind() == Field.Kind.PASSWORD && existing != null;
        if (text.isEmpty()) {
            return field.required() && !editingPassword ? field.label() + " is required" : null;
        }
        return switch (field.kind()) {
            case EMAIL -> Validators.email(text);
            case PHONE -> Validators.phone(text);
            case USERNAME -> Validators.username(text);
            case PASSWORD -> Validators.password(text);
            case DATE -> {
                String error = Validators.pastDate(text);
                if (error == null && field.column().equals("dob")
                        && Validators.parseDate(text).isAfter(LocalDate.now().minusDays(1))) {
                    error = "Enter a real date of birth";
                }
                yield error;
            }
            default -> null;
        };
    }

    private void showError(Field field, String error) {
        errors.get(field).setText(error == null ? " " : error);
        JComponent input = inputs.get(field);
        input.putClientProperty(FlatClientProperties.OUTLINE, error == null ? null : FlatClientProperties.OUTLINE_ERROR);
    }
}
