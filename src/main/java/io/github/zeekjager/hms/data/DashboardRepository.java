package io.github.zeekjager.hms.data;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Numbers for the dashboard, scoped to the signed-in user like the appointment list. */
public final class DashboardRepository {

    public record Dashboard(long doctors, long availableDoctors, long patients, long receptionists,
                            long today, Map<Appointment.Status, Long> byStatus, long distinctPatients,
                            Map<LocalDate, Long> week, Map<String, Long> bySpecialization,
                            List<Appointment> upcoming) {

        public long status(Appointment.Status status) {
            return byStatus.getOrDefault(status, 0L);
        }

        public long totalAppointments() {
            return byStatus.values().stream().mapToLong(Long::longValue).sum();
        }
    }

    private final AppointmentRepository appointments = new AppointmentRepository();

    public Dashboard load(User user) {
        String scope = switch (user.role()) {
            case DOCTOR -> "doctor_id = ?";
            case PATIENT -> "patient_id = ?";
            default -> "? IS NOT NULL";
        };

        Map<Appointment.Status, Long> byStatus = new LinkedHashMap<>();
        for (Appointment.Status s : Appointment.Status.values()) {
            byStatus.put(s, 0L);
        }
        Sql.query("SELECT status, COUNT(*) FROM appointments WHERE " + scope + " GROUP BY status",
                rs -> byStatus.put(Appointment.Status.of(rs.getString(1)), rs.getLong(2)), user.id());

        LocalDate start = LocalDate.now().minusDays(3);
        Map<LocalDate, Long> week = new LinkedHashMap<>();
        for (int i = 0; i < 7; i++) {
            week.put(start.plusDays(i), 0L);
        }
        Sql.query("SELECT app_date, COUNT(*) FROM appointments WHERE " + scope
                        + " AND status <> 'Cancelled' AND app_date BETWEEN ? AND ? GROUP BY app_date",
                rs -> week.put(rs.getDate(1).toLocalDate(), rs.getLong(2)), user.id(), start, start.plusDays(6));

        Map<String, Long> bySpecialization = new LinkedHashMap<>();
        Sql.query("SELECT specialization, COUNT(*) AS n FROM doctors GROUP BY specialization ORDER BY n DESC, specialization LIMIT 6",
                rs -> bySpecialization.put(rs.getString(1), rs.getLong(2)));

        return new Dashboard(
                Sql.count("SELECT COUNT(*) FROM doctors"),
                Sql.count("SELECT COUNT(*) FROM doctors WHERE available"),
                Sql.count("SELECT COUNT(*) FROM patients"),
                Sql.count("SELECT COUNT(*) FROM receptionists"),
                Sql.count("SELECT COUNT(*) FROM appointments WHERE " + scope
                        + " AND app_date = ? AND status <> 'Cancelled'", user.id(), LocalDate.now()),
                byStatus,
                Sql.count("SELECT COUNT(DISTINCT patient_id) FROM appointments WHERE " + scope, user.id()),
                week,
                bySpecialization,
                appointments.upcoming(user, 5));
    }
}
