package com.hospital.hms.exception;

/**
 * Custom exception thrown when a requested Patient, Doctor, or Appointment
 * record cannot be found in the H2 database.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resourceName, Object identifier) {
        super(resourceName + " not found with identifier: " + identifier);
    }
}
