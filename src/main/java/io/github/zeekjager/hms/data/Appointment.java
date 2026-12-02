package io.github.zeekjager.hms.data;

import java.time.LocalDate;
import java.time.LocalTime;

/** An appointment joined with the names of the patient and doctor. */
public record Appointment(long id, long patientId, String patientName, long doctorId, String doctorName,
                          String specialization, LocalDate date, LocalTime time, String reason, Status status) {

    public enum Status {
        SCHEDULED("Scheduled"), COMPLETED("Completed"), CANCELLED("Cancelled");

        private final String label;

        Status(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }

        public static Status of(String label) {
            for (Status s : values()) {
                if (s.label.equalsIgnoreCase(label)) {
                    return s;
                }
            }
            throw new IllegalArgumentException("Unknown status " + label);
        }
    }
}
