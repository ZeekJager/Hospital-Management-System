package io.github.zeekjager.hms.data;

import static io.github.zeekjager.hms.data.Field.Kind.AGE;
import static io.github.zeekjager.hms.data.Field.Kind.AREA;
import static io.github.zeekjager.hms.data.Field.Kind.DATE;
import static io.github.zeekjager.hms.data.Field.Kind.EMAIL;
import static io.github.zeekjager.hms.data.Field.Kind.PASSWORD;
import static io.github.zeekjager.hms.data.Field.Kind.PHONE;
import static io.github.zeekjager.hms.data.Field.Kind.USERNAME;
import static io.github.zeekjager.hms.data.Field.Kind.YES_NO;

import java.util.List;

/** The people the system manages. Column names here are constants, never user input. */
public enum EntityType {

    DOCTOR("doctors", "Doctor", "Doctors", "stethoscope", List.of(
            Field.text("name", "Full name").listed(),
            Field.of("username", "Username", USERNAME),
            Field.of("password", "Password", PASSWORD),
            Field.choice("specialization", "Specialization", Field.SPECIALIZATIONS).listed(),
            Field.text("clinic_no", "Clinic room").listed(),
            Field.of("phone", "Phone", PHONE).listed(),
            Field.of("email", "Email", EMAIL).listed(),
            Field.choice("gender", "Gender", Field.GENDERS),
            Field.of("dob", "Date of birth", DATE),
            Field.choice("blood", "Blood group", Field.BLOOD_GROUPS),
            Field.text("city", "City"),
            Field.of("joining_date", "Joined on", DATE),
            Field.of("available", "Status", YES_NO).listed(),
            Field.of("address", "Address", AREA).optional())),

    PATIENT("patients", "Patient", "Patients", "users", List.of(
            Field.text("name", "Full name").listed(),
            Field.text("father_name", "Father's name").optional(),
            Field.of("username", "Username", USERNAME),
            Field.of("password", "Password", PASSWORD),
            Field.choice("gender", "Gender", Field.GENDERS).listed(),
            Field.of("dob", "Date of birth", DATE),
            Field.of("age", "Age", AGE).listed(),
            Field.choice("blood", "Blood group", Field.BLOOD_GROUPS).listed(),
            Field.of("phone", "Phone", PHONE).listed(),
            Field.of("email", "Email", EMAIL),
            Field.choice("marital_status", "Marital status", Field.MARITAL),
            Field.text("city", "City").listed(),
            Field.choice("needed_specialization", "Needs", Field.SPECIALIZATIONS).listed(),
            Field.of("address", "Address", AREA).optional())),

    RECEPTIONIST("receptionists", "Receptionist", "Receptionists", "headset", List.of(
            Field.text("name", "Full name").listed(),
            Field.of("username", "Username", USERNAME),
            Field.of("password", "Password", PASSWORD),
            Field.text("qualification", "Qualification").listed(),
            Field.of("phone", "Phone", PHONE).listed(),
            Field.of("email", "Email", EMAIL).listed(),
            Field.choice("gender", "Gender", Field.GENDERS),
            Field.of("dob", "Date of birth", DATE),
            Field.choice("blood", "Blood group", Field.BLOOD_GROUPS),
            Field.text("city", "City").listed(),
            Field.of("joining_date", "Joined on", DATE).listed(),
            Field.of("address", "Address", AREA).optional()));

    private final String table;
    private final String singular;
    private final String plural;
    private final String icon;
    private final List<Field> fields;

    EntityType(String table, String singular, String plural, String icon, List<Field> fields) {
        this.table = table;
        this.singular = singular;
        this.plural = plural;
        this.icon = icon;
        this.fields = fields;
    }

    public String table() {
        return table;
    }

    public String singular() {
        return singular;
    }

    public String plural() {
        return plural;
    }

    public String icon() {
        return icon;
    }

    public List<Field> fields() {
        return fields;
    }

    /** Columns shown in the list view; the first is always the person's name. */
    public List<Field> listedFields() {
        return fields.stream().filter(Field::inList).toList();
    }
}
