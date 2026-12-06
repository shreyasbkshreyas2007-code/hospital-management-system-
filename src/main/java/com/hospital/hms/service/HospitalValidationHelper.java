package com.hospital.hms.service;

import com.hospital.hms.exception.InvalidHospitalDataException;

import java.util.regex.Pattern;

/**
 * Shared validation helper used across services to keep business rules DRY.
 */
public final class HospitalValidationHelper {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9+\\-\\s()]{7,20}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private HospitalValidationHelper() {
    }

    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidHospitalDataException("FIELD_REQUIRED", fieldName + " is required.");
        }
        return value.trim();
    }

    public static void validateContactDetails(String phone, String email) {
        String cleanPhone = requireNonBlank(phone, "Phone number");
        String cleanEmail = requireNonBlank(email, "Email address");

        if (!PHONE_PATTERN.matcher(cleanPhone).matches()) {
            throw new InvalidHospitalDataException("INVALID_PHONE",
                    "Phone number must contain 7 to 20 valid digits/characters.");
        }
        if (!EMAIL_PATTERN.matcher(cleanEmail).matches()) {
            throw new InvalidHospitalDataException("INVALID_EMAIL",
                    "Please provide a valid email address (e.g., name@example.com).");
        }
    }
}
