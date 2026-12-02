package io.github.zeekjager.hms.ui.components;

import io.github.zeekjager.hms.ui.Theme;
import net.miginfocom.swing.MigLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.function.Function;

/** Shared table styling and cell renderers. */
public final class Tables {

    private Tables() {
    }

    public static JScrollPane style(JTable table) {
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setFocusable(false);
        table.setAutoCreateRowSorter(false);
        table.getTableHeader().setReorderingAllowed(false);
        table.setDefaultRenderer(Object.class, new TextRenderer(false));
        table.setDefaultRenderer(Number.class, new TextRenderer(false));
        table.setDefaultRenderer(java.time.LocalDate.class, new TextRenderer(false));
        JTableHeader header = table.getTableHeader();
        header.setDefaultRenderer(new HeaderRenderer());
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        return scroll;
    }

    /** Small uppercase muted header text. */
    static final class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, value, false, false, row, col);
            setText(value == null ? "" : value.toString().toUpperCase());
            setFont(Theme.semibold(11f));
            setForeground(Theme.muted());
            setBackground(Theme.card());
            setBorder(new EmptyBorder(0, col == 0 ? 22 : 12, 0, 12));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setColor(Theme.border());
            g.fillRect(0, getHeight() - 1, getWidth(), 1);
        }
    }

    /** Plain text cell, optionally muted. */
    public static class TextRenderer extends DefaultTableCellRenderer {
        private static final java.time.format.DateTimeFormatter DATE = java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy");
        private final boolean muted;

        public TextRenderer(boolean muted) {
            this.muted = muted;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean focus, int row, int col) {
            Object shown = value == null ? "—"
                    : value instanceof java.time.LocalDate d ? d.format(DATE) : value;
            super.getTableCellRendererComponent(t, shown, sel, false, row, col);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(Theme.regular(13f));
            setForeground(muted ? Theme.muted() : Theme.text());
            setBorder(new EmptyBorder(0, col == 0 ? 22 : 12, 0, 12));
            if (!sel) {
                setBackground(Theme.card());
            }
            return this;
        }
    }

    /** Avatar, bold name and a muted subtitle line. */
    public static final class PersonRenderer extends JPanel implements TableCellRenderer {
        private final Function<Object, String[]> names;
        private final JLabel title = new JLabel();
        private final JLabel subtitle = new JLabel();
        private String avatarName = "";

        /** @param names maps the cell value to {name, subtitle} */
        public PersonRenderer(Function<Object, String[]> names) {
            super(new MigLayout("insets 0 62 0 8, gap 0, wrap, aligny center", "[grow]", "[]1[]"));
            this.names = names;
            add(title);
            add(subtitle);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean focus, int row, int col) {
            String[] parts = names.apply(value);
            avatarName = parts[0];
            title.setText(parts[0]);
            title.setFont(Theme.semibold(13.5f));
            title.setForeground(Theme.text());
            subtitle.setText(parts[1]);
            subtitle.setFont(Theme.regular(12f));
            subtitle.setForeground(Theme.muted());
            setBackground(sel ? t.getSelectionBackground() : Theme.card());
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Avatar.paintAvatar((Graphics2D) g, avatarName, 20, (getHeight() - 34) / 2, 34);
        }
    }

    /** Renders a {@link Pill}; the function maps the cell value to its text and colour. */
    public static final class PillRenderer extends JPanel implements TableCellRenderer {
        private final Pill pill = new Pill("", Theme.INFO);
        private final Function<Object, Object[]> style;

        /** @param style maps the cell value to {String text, Color color} */
        public PillRenderer(Function<Object, Object[]> style) {
            super(new MigLayout("insets 0 12 0 0, aligny center"));
            this.style = style;
            add(pill);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean focus, int row, int col) {
            Object[] s = style.apply(value);
            pill.set((String) s[0], (Color) s[1]);
            setBackground(sel ? t.getSelectionBackground() : Theme.card());
            return this;
        }
    }

    /** Text with a leading icon, e.g. a clock next to a time. */
    public static class IconTextRenderer extends TextRenderer {
        private final String icon;

        public IconTextRenderer(String icon) {
            super(false);
            this.icon = icon;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, value, sel, focus, row, col);
            setIcon(io.github.zeekjager.hms.ui.Icons.muted(icon, 15));
            setIconTextGap(8);
            setHorizontalAlignment(SwingConstants.LEFT);
            return this;
        }
    }

    /** A centred hint shown when a table or list has no rows. */
    public static JLabel emptyLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(Theme.regular(13f));
        label.setForeground(Theme.muted());
        label.setBorder(new EmptyBorder(30, 0, 30, 0));
        return label;
    }
}
