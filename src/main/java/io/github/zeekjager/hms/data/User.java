package io.github.zeekjager.hms.data;

/** The signed-in account. */
public record User(Role role, long id, String username, String name) {

    public String firstName() {
        String trimmed = name == null ? "" : name.trim();
        int space = trimmed.indexOf(' ');
        return space > 0 ? trimmed.substring(0, space) : trimmed;
    }

    public String displayName() {
        return role == Role.DOCTOR ? "Dr. " + name : name;
    }

    public User withName(String newName) {
        return new User(role, id, username, newName);
    }
}
