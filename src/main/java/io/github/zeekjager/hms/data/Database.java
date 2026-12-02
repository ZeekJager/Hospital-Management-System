package io.github.zeekjager.hms.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Opens JDBC connections. Settings come from environment variables (or JVM
 * system properties with the same name) so no credentials live in the code.
 */
public final class Database {

    private static final String URL = setting("HMS_DB_URL",
            "jdbc:mysql://localhost:3306/hospital?allowPublicKeyRetrieval=true&useSSL=false");
    private static final String USER = setting("HMS_DB_USER", "hms");
    private static final String PASSWORD = setting("HMS_DB_PASSWORD", "hms");

    private Database() {
    }

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** Host and schema shown to the user when the database can't be reached. */
    public static String describe() {
        String withoutPrefix = URL.replaceFirst("^jdbc:mysql://", "");
        int query = withoutPrefix.indexOf('?');
        return query >= 0 ? withoutPrefix.substring(0, query) : withoutPrefix;
    }

    private static String setting(String name, String fallback) {
        String value = System.getProperty(name, System.getenv(name));
        return value == null || value.isBlank() ? fallback : value;
    }
}
