package com.hospital.hms.model;

import com.hospital.hms.exception.InvalidHospitalDataException;

/**
 * Enum representing the lifecycle states of a hospital appointment.
 *
 * <p>OOP Concept Demonstrated: Enumerated Type (enum) and Enum.valueOf().
 */
public enum AppointmentStatus {
    BOOKED("Booked"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    private final String displayName;

    AppointmentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Parses a user-supplied status string using AppointmentStatus.valueOf(...).
     * Demonstrates try-catch-throw-finally with our custom exception.
     *
     * @param statusInput raw text entered or submitted by the user
     * @return matching AppointmentStatus constant
     */
    public static AppointmentStatus parseFromInput(String statusInput) {
        boolean parseCompleted = false;
        try {
            if (statusInput == null || statusInput.trim().isEmpty()) {
                throw new InvalidHospitalDataException("STATUS_REQUIRED",
                        "Appointment status cannot be blank.");
            }
            String normalized = statusInput.trim().toUpperCase();
            // Explicitly use Enum.valueOf() as required by the OOP specification
            AppointmentStatus parsed = AppointmentStatus.valueOf(normalized);
            parseCompleted = true;
            return parsed;
        } catch (IllegalArgumentException ex) {
            throw new InvalidHospitalDataException(
                    "INVALID_STATUS",
                    "Invalid appointment status '" + statusInput
                            + "'. Allowed values are: BOOKED, COMPLETED, CANCELLED.");
        } finally {
            // The finally block always executes regardless of success or exception
            if (!parseCompleted) {
                // Diagnostic hook showing finally execution during failed parsing
                System.getLogger(AppointmentStatus.class.getName())
                        .log(System.Logger.Level.DEBUG, "Status parse attempt finished for input: {0}", statusInput);
            }
        }
    }
}
