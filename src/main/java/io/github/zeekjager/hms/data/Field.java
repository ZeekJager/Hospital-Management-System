package io.github.zeekjager.hms.data;

import java.util.List;

/**
 * Describes one column of a managed entity: how it is stored, labelled,
 * validated and whether it appears in the list view. Forms and tables are
 * generated from these descriptions.
 */
public record Field(String column, String label, Kind kind, boolean required, boolean inList, List<String> options) {

    public enum Kind { TEXT, USERNAME, PASSWORD, EMAIL, PHONE, DATE, CHOICE, AREA, YES_NO, AGE }

    public static final List<String> GENDERS = List.of("Female", "Male");
    public static final List<String> BLOOD_GROUPS = List.of("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");
    public static final List<String> MARITAL = List.of("Single", "Married", "Divorced", "Widowed");
    public static final List<String> SPECIALIZATIONS = List.of(
            "Cardiology", "Dermatology", "ENT", "General Medicine", "Gynecology",
            "Neurology", "Ophthalmology", "Orthopedics", "Pediatrics", "Psychiatry");

    public static Field text(String column, String label) {
        return new Field(column, label, Kind.TEXT, true, false, List.of());
    }

    public static Field of(String column, String label, Kind kind) {
        return new Field(column, label, kind, true, false, List.of());
    }

    public static Field choice(String column, String label, List<String> options) {
        return new Field(column, label, Kind.CHOICE, true, false, options);
    }

    public Field listed() {
        return new Field(column, label, kind, required, true, options);
    }

    public Field optional() {
        return new Field(column, label, kind, false, inList, options);
    }

    /** Stored in the database (AGE is derived from the date of birth). */
    public boolean persisted() {
        return kind != Kind.AGE;
    }

    /** Database column the value is written to. */
    public String storageColumn() {
        return kind == Kind.PASSWORD ? "password_hash" : column;
    }
}
