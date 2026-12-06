package com.hospital.hms.exception;

/**
 * Custom exception class for invalid patient, doctor, or appointment data.
 *
 * <p>OOP Concept Demonstrated: Custom (User-Defined) Exception.
 * Extending RuntimeException allows clean integration with Spring Boot services
 * while still letting us explicitly throw, catch, and handle validation errors
 * using try-catch-finally blocks.
 */
public class InvalidHospitalDataException extends RuntimeException {

    private final String errorCode;

    public InvalidHospitalDataException(String message) {
        super(message);
        this.errorCode = "HMS-VALIDATION-ERROR";
    }

    public InvalidHospitalDataException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public InvalidHospitalDataException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "HMS-VALIDATION-ERROR";
    }

    public String getErrorCode() {
        return errorCode;
    }
}
