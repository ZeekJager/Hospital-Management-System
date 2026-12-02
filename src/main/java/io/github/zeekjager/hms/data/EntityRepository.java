package io.github.zeekjager.hms.data;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Create, read, update and delete for doctors, patients and receptionists.
 * SQL is built only from the column constants in {@link EntityType}; every
 * value travels as a bound parameter, and passwords are stored as BCrypt hashes.
 */
public final class EntityRepository {

    private final EntityType type;

    public EntityRepository(EntityType type) {
        this.type = type;
    }

    public EntityType type() {
        return type;
    }

    public List<Map<String, Object>> findAll() {
        return Sql.query("SELECT " + readColumns() + " FROM " + type.table() + " ORDER BY name", this::map);
    }

    public Optional<Map<String, Object>> findById(long id) {
        return Sql.query("SELECT " + readColumns() + " FROM " + type.table() + " WHERE id = ?", this::map, id)
                .stream().findFirst();
    }

    /** Inserts a row; {@code values} is keyed by {@link Field#column()}. Returns the new id. */
    public long insert(Map<String, Object> values) {
        List<String> columns = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        for (Field field : type.fields()) {
            if (!field.persisted()) {
                continue;
            }
            columns.add(field.storageColumn());
            params.add(storageValue(field, values.get(field.column())));
        }
        String placeholders = String.join(", ", columns.stream().map(c -> "?").toList());
        Sql.update("INSERT INTO " + type.table() + " (" + String.join(", ", columns) + ") VALUES (" + placeholders + ")",
                params.toArray());
        return Sql.count("SELECT id FROM " + type.table() + " WHERE username = ?", values.get("username"));
    }

    /** Updates a row. A blank password keeps the current one. */
    public void update(long id, Map<String, Object> values) {
        List<String> assignments = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        for (Field field : type.fields()) {
            if (!field.persisted()) {
                continue;
            }
            Object value = values.get(field.column());
            if (field.kind() == Field.Kind.PASSWORD && (value == null || value.toString().isBlank())) {
                continue;
            }
            assignments.add(field.storageColumn() + " = ?");
            params.add(storageValue(field, value));
        }
        params.add(id);
        Sql.update("UPDATE " + type.table() + " SET " + String.join(", ", assignments) + " WHERE id = ?", params.toArray());
    }

    public void delete(long id) {
        Sql.update("DELETE FROM " + type.table() + " WHERE id = ?", id);
    }

    public boolean usernameTaken(String username, Long exceptId) {
        long existing = Sql.count("SELECT COUNT(*) FROM " + type.table() + " WHERE username = ? AND id <> ?",
                username, exceptId == null ? -1 : exceptId);
        return existing > 0;
    }

    private String readColumns() {
        List<String> columns = new ArrayList<>();
        columns.add("id");
        for (Field field : type.fields()) {
            if (field.persisted() && field.kind() != Field.Kind.PASSWORD) {
                columns.add(field.column());
            }
        }
        return String.join(", ", columns);
    }

    private Map<String, Object> map(ResultSet rs) throws SQLException {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", rs.getLong("id"));
        for (Field field : type.fields()) {
            if (field.persisted() && field.kind() != Field.Kind.PASSWORD) {
                Object value = Sql.read(rs, field.column());
                if (field.kind() == Field.Kind.YES_NO && value instanceof Number n) {
                    value = n.intValue() != 0;
                }
                row.put(field.column(), value);
            }
        }
        return row;
    }

    private static Object storageValue(Field field, Object value) {
        if (value instanceof String s) {
            String trimmed = s.trim();
            if (trimmed.isEmpty()) {
                return null;
            }
            return switch (field.kind()) {
                case PASSWORD -> PasswordHasher.hash(s);
                case DATE -> Validators.parseDate(trimmed);
                default -> trimmed;
            };
        }
        return value;
    }
}
