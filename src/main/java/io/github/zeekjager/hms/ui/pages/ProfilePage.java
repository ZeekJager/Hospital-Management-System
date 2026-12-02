package io.github.zeekjager.hms.ui.pages;

import com.formdev.flatlaf.FlatClientProperties;
import io.github.zeekjager.hms.data.AccountService;
import io.github.zeekjager.hms.data.AccountService.Profile;
import io.github.zeekjager.hms.data.Validators;
import io.github.zeekjager.hms.ui.Icons;
import io.github.zeekjager.hms.ui.MainFrame;
import io.github.zeekjager.hms.ui.Theme;
import io.github.zeekjager.hms.ui.components.Async;
import io.github.zeekjager.hms.ui.components.Avatar;
import io.github.zeekjager.hms.ui.components.Card;
import io.github.zeekjager.hms.ui.components.GradientPanel;
import io.github.zeekjager.hms.ui.components.Labels;
import io.github.zeekjager.hms.ui.components.Pill;
import io.github.zeekjager.hms.ui.components.PrimaryButton;
import io.github.zeekjager.hms.ui.components.ScrollPage;
import io.github.zeekjager.hms.ui.components.Toast;
import net.miginfocom.swing.MigLayout;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;

/** The signed-in user's own details and password. */
public final class ProfilePage extends Page {

    private final AccountService accounts = new AccountService();
    private final Avatar avatar;
    private final JLabel name = Labels.title(" ", 20f);
    private final JLabel handle = Labels.muted(" ", 13f);
    private final JLabel email = Labels.body("—");
    private final JLabel phone = Labels.body("—");
    private final JLabel city = Labels.body("—");

    private final JTextField nameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JTextField phoneField = new JTextField();
    private final JTextField cityField = new JTextField();
    private final JPasswordField current = password("Current password");
    private final JPasswordField replacement = password("At least 6 characters");
    private final JPasswordField confirm = password("Type it again");

    public ProfilePage(MainFrame app) {
        super(app, MainFrame.PROFILE, "My profile", "user");
        avatar = new Avatar(user.name(), 88);
        ScrollPage body = new ScrollPage(new MigLayout("insets 0 34 34 34, fillx, gap 20", "[340!,fill][grow,fill]", "[top]"));

        Card identity = new Card(new MigLayout("insets 0, wrap, fillx, gap 0", "[grow,fill]"));
        identity.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 26, 1));
        GradientPanel cover = new GradientPanel(new MigLayout("insets 0"), 20, 0.6f);
        identity.add(cover, "h 96!");
        JPanel center = new JPanel(new MigLayout("insets 0 24 0 24, wrap, fillx, gap 0", "[center,grow]"));
        center.setOpaque(false);
        center.add(avatar, "gaptop -46, gapbottom 12");
        center.add(name, "gapbottom 4");
        center.add(handle, "gapbottom 12");
        center.add(new Pill(user.role().label(), Theme.PRIMARY_BRIGHT), "gapbottom 20");
        identity.add(center);
        JPanel contact = new JPanel(new MigLayout("insets 0 26 0 26, wrap, fillx, gap 14", "[grow,fill]"));
        contact.setOpaque(false);
        contact.add(iconRow("mail", email));
        contact.add(iconRow("phone", phone));
        contact.add(iconRow("map-pin", city));
        identity.add(contact);
        body.add(identity);

        JPanel right = new JPanel(new MigLayout("insets 0, wrap, fillx, gap 20", "[grow,fill]"));
        right.setOpaque(false);
        right.add(detailsCard());
        right.add(passwordCard());
        body.add(right);

        add(body.wrap(), BorderLayout.CENTER);
    }

    private JComponent detailsCard() {
        Card card = new Card(new MigLayout("insets 4 6 4 6, wrap 2, fillx, gap 18 6", "[grow,sg][grow,sg]"));
        card.add(Labels.heading("Personal details"), "span 2");
        card.add(Labels.muted("Shown to staff when you book or are booked."), "span 2, gapbottom 14");
        card.add(labelled("Full name", nameField, "user"), "growx");
        card.add(labelled("Email", emailField, "mail"), "growx");
        card.add(labelled("Phone", phoneField, "phone"), "growx");
        card.add(labelled("City", cityField, "map-pin"), "growx");
        PrimaryButton save = new PrimaryButton("Save changes", Icons.get("check", 17, Color.WHITE));
        save.addActionListener(e -> saveDetails());
        card.add(save, "span 2, alignx right, growx 0, gaptop 10, h 42!");
        return card;
    }

    private JComponent passwordCard() {
        Card card = new Card(new MigLayout("insets 4 6 4 6, wrap 3, fillx, gap 18 6", "[grow,sg][grow,sg][grow,sg]"));
        card.add(Labels.heading("Change password"), "span 3");
        card.add(Labels.muted("Passwords are stored as BCrypt hashes, never in plain text."), "span 3, gapbottom 14");
        card.add(labelled("Current password", current, null), "growx");
        card.add(labelled("New password", replacement, null), "growx");
        card.add(labelled("Confirm new password", confirm, null), "growx");
        PrimaryButton change = new PrimaryButton("Update password", Icons.get("key", 17, Color.WHITE));
        change.addActionListener(e -> changePassword());
        card.add(change, "span 3, alignx right, growx 0, gaptop 10, h 42!");
        return card;
    }

    private static JPanel labelled(String label, JTextField field, String icon) {
        JPanel p = new JPanel(new MigLayout("insets 0, wrap, fillx, gap 6", "[grow,fill]"));
        p.setOpaque(false);
        p.add(Labels.field(label));
        if (icon != null) {
            field.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, Icons.muted(icon, 16));
        }
        p.add(field, "h 40!");
        return p;
    }

    private static JPanel iconRow(String icon, JLabel value) {
        JPanel row = new JPanel(new MigLayout("insets 0, gap 12", "[][grow]"));
        row.setOpaque(false);
        row.add(new JLabel(Icons.get(icon, 17, Theme.PRIMARY_BRIGHT)));
        row.add(value, "wmin 0");
        return row;
    }

    private static JPasswordField password(String placeholder) {
        JPasswordField field = new JPasswordField();
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        field.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
        return field;
    }

    @Override
    public String subtitle() {
        return "Your contact details and sign-in";
    }

    @Override
    public void refresh() {
        Async.run(this, () -> accounts.profile(user), this::show);
    }

    private void show(Profile p) {
        avatar.setName(p.name());
        name.setText((user.role() == io.github.zeekjager.hms.data.Role.DOCTOR ? "Dr. " : "") + p.name());
        handle.setText("@" + p.username() + "  ·  ID " + user.id());
        email.setText(orDash(p.email()));
        phone.setText(orDash(p.phone()));
        city.setText(orDash(p.city()));
        nameField.setText(p.name());
        emailField.setText(p.email());
        phoneField.setText(p.phone());
        cityField.setText(p.city());
    }

    private static String orDash(String s) {
        return s == null || s.isBlank() ? "—" : s;
    }

    private void saveDetails() {
        String n = nameField.getText().trim();
        String e = emailField.getText().trim();
        String ph = phoneField.getText().trim();
        String c = cityField.getText().trim();
        String error = n.isEmpty() || e.isEmpty() || ph.isEmpty() || c.isEmpty() ? "Name, email, phone and city are all required"
                : Validators.email(e) != null ? Validators.email(e)
                : Validators.phone(ph) != null ? Validators.phone(ph) : null;
        if (error != null) {
            Toast.show(this, error, Toast.Kind.ERROR);
            return;
        }
        Async.run(this, () -> {
            accounts.updateProfile(user, n, e, ph, c);
            return accounts.profile(user);
        }, profile -> {
            app.setUser(user.withName(profile.name()));
            show(profile);
            Toast.show(this, "Your details were saved", Toast.Kind.SUCCESS);
        });
    }

    private void changePassword() {
        String now = new String(current.getPassword());
        String next = new String(replacement.getPassword());
        String error = now.isEmpty() ? "Enter your current password"
                : Validators.password(next) != null ? Validators.password(next)
                : !next.equals(new String(confirm.getPassword())) ? "The new passwords don't match" : null;
        if (error != null) {
            Toast.show(this, error, Toast.Kind.ERROR);
            return;
        }
        Async.run(this, () -> {
            accounts.changePassword(user, now, next);
            return null;
        }, ignored -> {
            current.setText("");
            replacement.setText("");
            confirm.setText("");
            Toast.show(this, "Password updated", Toast.Kind.SUCCESS);
        });
    }
}
