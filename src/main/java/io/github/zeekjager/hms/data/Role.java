package io.github.zeekjager.hms.data;

/** The four kinds of account. Each role has its own table of users. */
public enum Role {
    ADMIN("Admin", "admins", "Manage everything"),
    DOCTOR("Doctor", "doctors", "Your patients & visits"),
    RECEPTIONIST("Receptionist", "receptionists", "Front desk & booking"),
    PATIENT("Patient", "patients", "Your appointments");

    private final String label;
    private final String table;
    private final String description;

    Role(String label, String table, String description) {
        this.label = label;
        this.table = table;
        this.description = description;
    }

    public String label() {
        return label;
    }

    public String table() {
        return table;
    }

    public String description() {
        return description;
    }

    /** Admins and receptionists see the whole hospital, not just their own records. */
    public boolean isStaff() {
        return this == ADMIN || this == RECEPTIONIST;
    }
}
