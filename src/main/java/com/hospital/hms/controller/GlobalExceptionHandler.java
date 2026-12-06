package com.hospital.hms.controller;

import com.hospital.hms.exception.InvalidHospitalDataException;
import com.hospital.hms.exception.ResourceNotFoundException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Global exception handler translating unhandled domain exceptions into
 * clean user-friendly error pages without exposing stack traces.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleNotFound(ResourceNotFoundException ex, Model model) {
        model.addAttribute("errorTitle", "Record Not Found");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error-page";
    }

    @ExceptionHandler(InvalidHospitalDataException.class)
    public String handleValidation(InvalidHospitalDataException ex, Model model) {
        model.addAttribute("errorTitle", "Validation Error (" + ex.getErrorCode() + ")");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error-page";
    }
}
