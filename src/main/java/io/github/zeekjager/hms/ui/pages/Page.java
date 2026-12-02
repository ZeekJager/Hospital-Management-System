package io.github.zeekjager.hms.ui.pages;

import io.github.zeekjager.hms.data.User;
import io.github.zeekjager.hms.ui.MainFrame;

import javax.swing.JPanel;
import java.awt.BorderLayout;

/** One screen reachable from the sidebar. */
public abstract class Page extends JPanel {

    protected final MainFrame app;
    protected final User user;
    private final String id;
    private final String title;
    private final String icon;

    protected Page(MainFrame app, String id, String title, String icon) {
        super(new BorderLayout());
        this.app = app;
        this.user = app.user();
        this.id = id;
        this.title = title;
        this.icon = icon;
        setOpaque(false);
    }

    public String id() {
        return id;
    }

    public String title() {
        return title;
    }

    public String icon() {
        return icon;
    }

    /** Shown under the page title in the header. */
    public abstract String subtitle();

    /** Reloads data; called every time the page is shown. */
    public abstract void refresh();
}
