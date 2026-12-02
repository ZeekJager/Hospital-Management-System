package io.github.zeekjager.hms.data;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/** Input checks shared by every form. Each returns an error message, or null when the value is valid. */
public final class Validators {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9 ()-]{7,20}$");
    private static final Pattern USERNAME = Pattern.compile("^[a-zA-Z0-9._-]{3,50}$");

    private Validators() {
    }

    public static String email(String value) {
        return EMAIL.matcher(value.trim()).matches() ? null : "Enter a valid email address";
    }

    public static String phone(String value) {
        return PHONE.matcher(value.trim()).matches() ? null : "Use 7-20 digits, spaces or + ( ) -";
    }

    public static String username(String value) {
        return USERNAME.matcher(value.trim()).matches() ? null : "3-50 letters, digits, dots, dashes or underscores";
    }

    public static String password(String value) {
        return value.length() >= 6 ? null : "Use at least 6 characters";
    }

    public static String pastDate(String value) {
        LocalDate date = parseDate(value);
        if (date == null) {
            return "Use the format YYYY-MM-DD";
        }
        return date.isAfter(LocalDate.now()) ? "Date can't be in the future" : null;
    }

    public static LocalDate parseDate(String value) {
        if (value == null) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
