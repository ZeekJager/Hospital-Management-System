package io.github.zeekjager.hms.data;

import java.util.List;
import java.util.Optional;

/** Sign-in, password changes and the "my profile" details every role shares. */
public final class AccountService {

    /** Contact details every account table has. */
    public record Profile(String name, String username, String email, String phone, String city) {
    }

    private record Credentials(long id, String name, String hash) {
    }

    public Optional<User> login(Role role, String username, String password) {
        List<Credentials> rows = Sql.query(
                "SELECT id, name, password_hash FROM " + role.table() + " WHERE username = ?",
                rs -> new Credentials(rs.getLong("id"), rs.getString("name"), rs.getString("password_hash")),
                username.trim());
        if (rows.isEmpty() || !PasswordHasher.matches(password, rows.get(0).hash())) {
            return Optional.empty();
        }
        Credentials match = rows.get(0);
        return Optional.of(new User(role, match.id(), username.trim(), match.name()));
    }

    public Profile profile(User user) {
        return Sql.query("SELECT name, username, email, phone, city FROM " + user.role().table() + " WHERE id = ?",
                        rs -> new Profile(rs.getString("name"), rs.getString("username"), rs.getString("email"),
                                rs.getString("phone"), rs.getString("city")),
                        user.id())
                .stream().findFirst()
                .orElseThrow(() -> new DataException("Your account no longer exists."));
    }

    public void updateProfile(User user, String name, String email, String phone, String city) {
        Sql.update("UPDATE " + user.role().table() + " SET name = ?, email = ?, phone = ?, city = ? WHERE id = ?",
                name.trim(), blankToNull(email), blankToNull(phone), blankToNull(city), user.id());
    }

    public void changePassword(User user, String current, String replacement) {
        String hash = Sql.query("SELECT password_hash FROM " + user.role().table() + " WHERE id = ?",
                rs -> rs.getString(1), user.id()).stream().findFirst().orElse(null);
        if (!PasswordHasher.matches(current, hash)) {
            throw new DataException("Your current password is incorrect.");
        }
        Sql.update("UPDATE " + user.role().table() + " SET password_hash = ? WHERE id = ?",
                PasswordHasher.hash(replacement), user.id());
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
