package io.github.zeekjager.hms.ui;

import io.github.zeekjager.hms.data.User;
import io.github.zeekjager.hms.ui.components.Avatar;
import io.github.zeekjager.hms.ui.pages.Page;
import net.miginfocom.swing.MigLayout;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Dark navigation rail with the brand, page links and the signed-in user. */
final class Sidebar extends JPanel {

    private static final Color MUTED = new Color(0x94A3B8);
    private final Map<String, NavItem> items = new LinkedHashMap<>();
    private final JLabel userName = new JLabel();

    Sidebar(User user, List<Page> pages, Consumer<String> navigate, Runnable logout) {
        super(new MigLayout("insets 22 14 18 14, wrap, fillx, gap 0", "[grow,fill]", ""));
        setPreferredSize(new Dimension(252, 0));

        JPanel brand = new JPanel(new MigLayout("insets 0 6 0 0, gap 10", "[][]", "[]0[]"));
        brand.setOpaque(false);
        brand.add(new JLabel(Icons.app(38)), "spany 2");
        JLabel name = new JLabel("HiLCoE");
        name.setFont(Theme.bold(17f));
        name.setForeground(Color.WHITE);
        brand.add(name, "wrap");
        JLabel tag = new JLabel("Medical Group");
        tag.setFont(Theme.regular(12f));
        tag.setForeground(MUTED);
        brand.add(tag);
        add(brand, "gapbottom 30");

        JLabel section = new JLabel("WORKSPACE");
        section.setFont(Theme.semibold(10.5f));
        section.setForeground(new Color(0x64748B));
        add(section, "gapleft 12, gapbottom 8");

        for (Page page : pages) {
            NavItem item = new NavItem(page.title(), page.icon(), () -> navigate.accept(page.id()));
            items.put(page.id(), item);
            add(item, "h 44!, gapbottom 4");
        }

        add(new JLabel(), "pushy, growy");

        JPanel account = new JPanel(new MigLayout("insets 12, gap 10, fillx", "[][grow]", "[]0[]")) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 12));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
            }
        };
        account.setOpaque(false);
        account.add(new Avatar(user.name(), 38), "spany 2");
        userName.setText(user.displayName());
        userName.setFont(Theme.semibold(13f));
        userName.setForeground(Color.WHITE);
        account.add(userName, "wmin 0, wrap");
        JLabel role = new JLabel(user.role().label() + " · @" + user.username());
        role.setFont(Theme.regular(11.5f));
        role.setForeground(MUTED);
        account.add(role, "wmin 0");
        add(account, "gapbottom 8");

        NavItem out = new NavItem("Sign out", "logout", logout);
        add(out, "h 42!");
    }

    void select(String id) {
        items.forEach((key, item) -> item.setSelected(key.equals(id)));
    }

    void setUserName(String name) {
        userName.setText(name);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(Theme.sidebar());
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setPaint(new GradientPaint(0, 0, new Color(20, 184, 166, 38), 0, 260, new Color(20, 184, 166, 0)));
        g2.fillRect(0, 0, getWidth(), 260);
        g2.dispose();
    }

    /** One link in the rail. */
    private static final class NavItem extends JComponent {
        private final String text;
        private final javax.swing.Icon icon;
        private final javax.swing.Icon activeIcon;
        private boolean selected;
        private boolean hover;

        NavItem(String text, String iconName, Runnable action) {
            this.text = text;
            this.icon = Icons.get(iconName, 19, MUTED);
            this.activeIcon = Icons.get(iconName, 19, Color.WHITE);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    action.run();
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
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (selected) {
                g2.setPaint(new GradientPaint(0, 0, new Color(13, 148, 136, 235), w, 0, new Color(99, 102, 241, 200)));
                g2.fillRoundRect(0, 0, w, h, 14, 14);
            } else if (hover) {
                g2.setColor(new Color(255, 255, 255, 14));
                g2.fillRoundRect(0, 0, w, h, 14, 14);
            }
            (selected ? activeIcon : icon).paintIcon(this, g2, 14, (h - 19) / 2);
            g2.setFont(selected ? Theme.semibold(13.5f) : Theme.regular(13.5f));
            g2.setColor(selected || hover ? Color.WHITE : new Color(0xCBD5E1));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, 46, (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
