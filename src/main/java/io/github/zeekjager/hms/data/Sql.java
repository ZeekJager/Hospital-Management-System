package io.github.zeekjager.hms.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Small JDBC helpers: every statement is parameterised and every failure becomes a readable message. */
final class Sql {

    private static final int DUPLICATE_KEY = 1062;

    private Sql() {
    }

    interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    static <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        try (Connection c = Database.connect(); PreparedStatement ps = prepare(c, sql, params);
             ResultSet rs = ps.executeQuery()) {
            List<T> rows = new ArrayList<>();
            while (rs.next()) {
                rows.add(mapper.map(rs));
            }
            return rows;
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    static long count(String sql, Object... params) {
        List<Long> rows = query(sql, rs -> rs.getLong(1), params);
        return rows.isEmpty() ? 0 : rows.get(0);
    }

    static int update(String sql, Object... params) {
        try (Connection c = Database.connect(); PreparedStatement ps = prepare(c, sql, params)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    static PreparedStatement prepare(Connection c, String sql, Object... params) throws SQLException {
        PreparedStatement ps = c.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
        return ps;
    }

    /** Normalises JDBC values: dates become LocalDate, everything else is kept. */
    static Object read(ResultSet rs, String column) throws SQLException {
        Object value = rs.getObject(column);
        if (value instanceof java.sql.Date date) {
            return date.toLocalDate();
        }
        return value;
    }

    static LocalDate date(ResultSet rs, String column) throws SQLException {
        java.sql.Date date = rs.getDate(column);
        return date == null ? null : date.toLocalDate();
    }

    static DataException translate(SQLException e) {
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        if (state.startsWith("08") || e instanceof java.sql.SQLNonTransientConnectionException) {
            return new DataException("Can't reach the database at " + Database.describe()
                    + ". Start it with \"docker compose up -d\" and try again.", e);
        }
        if (e.getErrorCode() == DUPLICATE_KEY) {
            return new DataException("That username is already taken.", e);
        }
        return new DataException("Database error: " + e.getMessage(), e);
    }
}
