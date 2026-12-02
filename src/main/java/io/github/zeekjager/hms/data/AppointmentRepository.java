package io.github.zeekjager.hms.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Booking, listing and status changes for appointments, scoped to what each role may see. */
public final class AppointmentRepository {

    /** Bookable slots: every half hour from 09:00 to 16:30. */
    public static final List<LocalTime> SLOTS = java.util.stream.IntStream.range(0, 16)
            .mapToObj(i -> LocalTime.of(9, 0).plusMinutes(30L * i)).toList();

    private static final String SELECT = """
            SELECT a.id, a.patient_id, p.name AS patient_name, a.doctor_id, d.name AS doctor_name,
                   d.specialization, a.app_date, a.app_time, a.reason, a.status
            FROM appointments a
            JOIN patients p ON p.id = a.patient_id
            JOIN doctors d ON d.id = a.doctor_id
            """;

    /** Doctors see their own schedule, patients their own visits, staff see everything. */
    public List<Appointment> visibleTo(User user) {
        String order = " ORDER BY a.app_date DESC, a.app_time DESC";
        return switch (user.role()) {
            case DOCTOR -> Sql.query(SELECT + "WHERE a.doctor_id = ?" + order, this::map, user.id());
            case PATIENT -> Sql.query(SELECT + "WHERE a.patient_id = ?" + order, this::map, user.id());
            default -> Sql.query(SELECT + order, this::map);
        };
    }

    public List<Appointment> upcoming(User user, int limit) {
        String where = "WHERE a.status = 'Scheduled' AND a.app_date >= ? AND " + scope(user, "a.");
        return Sql.query(SELECT + where + " ORDER BY a.app_date, a.app_time LIMIT ?", this::map,
                LocalDate.now(), user.id(), limit);
    }

    public Set<LocalTime> takenSlots(long doctorId, LocalDate date) {
        return new HashSet<>(Sql.query(
                "SELECT app_time FROM appointments WHERE doctor_id = ? AND app_date = ? AND status = 'Scheduled'",
                rs -> rs.getTime(1).toLocalTime(), doctorId, date));
    }

    /**
     * Books a slot. The availability check and the insert run in one
     * transaction with a row lock on the doctor, so two receptionists can't
     * book the same slot at once.
     */
    public long book(long patientId, long doctorId, LocalDate date, LocalTime time, String reason) {
        if (date.isBefore(LocalDate.now())) {
            throw new DataException("Pick today or a later date.");
        }
        try (Connection c = Database.connect()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement lock = Sql.prepare(c,
                        "SELECT available FROM doctors WHERE id = ? FOR UPDATE", doctorId);
                     ResultSet rs = lock.executeQuery()) {
                    if (!rs.next() || !rs.getBoolean(1)) {
                        throw new DataException("This doctor isn't accepting appointments right now.");
                    }
                }
                try (PreparedStatement clash = Sql.prepare(c,
                        "SELECT COUNT(*) FROM appointments WHERE doctor_id = ? AND app_date = ? AND app_time = ? AND status = 'Scheduled'",
                        doctorId, date, time);
                     ResultSet rs = clash.executeQuery()) {
                    rs.next();
                    if (rs.getLong(1) > 0) {
                        throw new DataException("That time was just booked. Please choose another slot.");
                    }
                }
                long id;
                try (PreparedStatement insert = c.prepareStatement(
                        "INSERT INTO appointments (patient_id, doctor_id, app_date, app_time, reason) VALUES (?, ?, ?, ?, ?)",
                        PreparedStatement.RETURN_GENERATED_KEYS)) {
                    insert.setLong(1, patientId);
                    insert.setLong(2, doctorId);
                    insert.setObject(3, date);
                    insert.setObject(4, time);
                    insert.setString(5, reason == null || reason.isBlank() ? null : reason.trim());
                    insert.executeUpdate();
                    try (ResultSet keys = insert.getGeneratedKeys()) {
                        keys.next();
                        id = keys.getLong(1);
                    }
                }
                c.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw Sql.translate(e);
        }
    }

    /** Changes a scheduled appointment's status, checking the user may touch it. */
    public void setStatus(User user, long appointmentId, Appointment.Status status) {
        if (user.role() == Role.PATIENT && status != Appointment.Status.CANCELLED) {
            throw new DataException("Patients can only cancel their appointments.");
        }
        int changed = Sql.update("UPDATE appointments SET status = ? WHERE id = ? AND status = 'Scheduled' AND "
                + scope(user, ""), status.label(), appointmentId, user.id());
        if (changed == 0) {
            throw new DataException("Only scheduled appointments you're part of can be changed.");
        }
    }

    /** A condition with one bound parameter (the user's id) limiting rows to what the user may see. */
    private static String scope(User user, String alias) {
        return switch (user.role()) {
            case DOCTOR -> alias + "doctor_id = ?";
            case PATIENT -> alias + "patient_id = ?";
            default -> "? IS NOT NULL";
        };
    }

    private Appointment map(ResultSet rs) throws SQLException {
        return new Appointment(rs.getLong("id"), rs.getLong("patient_id"), rs.getString("patient_name"),
                rs.getLong("doctor_id"), rs.getString("doctor_name"), rs.getString("specialization"),
                Sql.date(rs, "app_date"), rs.getTime("app_time").toLocalTime(), rs.getString("reason"),
                Appointment.Status.of(rs.getString("status")));
    }
}
