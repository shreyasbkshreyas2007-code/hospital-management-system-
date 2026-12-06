package com.hospital.hms.service.impl;

import com.hospital.hms.dto.WrapperDemoResult;
import com.hospital.hms.exception.InvalidHospitalDataException;
import com.hospital.hms.model.AppointmentStatus;
import com.hospital.hms.model.ClinicNoticePanel;
import com.hospital.hms.model.Person;
import com.hospital.hms.model.Resizable;
import com.hospital.hms.repository.DoctorRepository;
import com.hospital.hms.repository.PatientRepository;
import com.hospital.hms.service.OopDemoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;

/**
 * Service backing the interactive OOP Concepts Showcase page (/oop-demo).
 * Demonstrates Polymorphism, Interface usage (Resizable), Wrapper Classes,
 * Autoboxing/Unboxing, Enum.valueOf(), and try-catch-throw-finally exception handling.
 */
@Service
@Transactional(readOnly = true)
public class OopDemoServiceImpl implements OopDemoService {

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final ClinicNoticePanel noticePanel = new ClinicNoticePanel();

    public OopDemoServiceImpl(PatientRepository patientRepository,
                              DoctorRepository doctorRepository) {
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    @Override
    public List<Person> getPolymorphicDirectory() {
        // Store both Patient and Doctor subclasses inside a List<Person> reference
        List<Person> people = new ArrayList<>();
        people.addAll(patientRepository.findAllByOrderByIdDesc());
        people.addAll(doctorRepository.findAllByOrderByDoctorCodeAsc());
        return people;
    }

    @Override
    public ClinicNoticePanel getCurrentPanel() {
        return noticePanel;
    }

    @Override
    public ClinicNoticePanel resizePanel(String widthInput, String heightInput) {
        String auditStatus = "STARTED";
        try {
            if (widthInput == null || widthInput.isBlank() || heightInput == null || heightInput.isBlank()) {
                throw new InvalidHospitalDataException("PANEL_INPUT_REQUIRED",
                        "Please enter both width and height integers.");
            }
            int parsedWidth = Integer.parseInt(widthInput.trim());
            int parsedHeight = Integer.parseInt(heightInput.trim());

            // Interact through the Resizable interface reference
            Resizable resizable = noticePanel;
            resizable.resizeWidth(parsedWidth);
            resizable.resizeHeight(parsedHeight);
            auditStatus = "RESIZED_OK";
            return noticePanel;
        } catch (NumberFormatException ex) {
            auditStatus = "NUMBER_FORMAT_ERROR";
            throw new InvalidHospitalDataException("INVALID_DIMENSION_NUMBER",
                    "Width and height must be whole numbers.");
        } finally {
            // Demonstrates finally block execution after try/catch
            System.getLogger(OopDemoServiceImpl.class.getName())
                    .log(System.Logger.Level.DEBUG, "Resizable panel operation state: {0}", auditStatus);
        }
    }

    @Override
    public WrapperDemoResult calculateAgeAndConsultationFee(String birthYearInput, String baseFeeInput) {
        try {
            if (birthYearInput == null || birthYearInput.isBlank() || baseFeeInput == null || baseFeeInput.isBlank()) {
                throw new InvalidHospitalDataException("WRAPPER_INPUT_REQUIRED",
                        "Birth year and base consultation fee are required.");
            }

            // Wrapper objects created via valueOf()
            Integer birthYear = Integer.valueOf(birthYearInput.trim());
            Double baseFee = Double.valueOf(baseFeeInput.trim());

            int currentYear = Year.now().getValue();
            // Unboxing Integer -> int for arithmetic validation
            int rawBirthYear = birthYear;
            if (rawBirthYear < 1900 || rawBirthYear > currentYear) {
                throw new InvalidHospitalDataException("INVALID_BIRTH_YEAR",
                        "Birth year must be between 1900 and " + currentYear + ".");
            }
            if (baseFee <= 0) {
                throw new InvalidHospitalDataException("INVALID_FEE",
                        "Base consultation fee must be greater than zero.");
            }

            // Autoboxing int -> Integer
            Integer calculatedAge = currentYear - rawBirthYear;

            // Unboxing Integer and Double in conditional calculation
            double finalAmount = baseFee;
            String category;
            if (calculatedAge >= 60) {
                finalAmount = baseFee * 0.80;
                category = "Senior Citizen (20% Discount)";
            } else if (calculatedAge <= 12) {
                finalAmount = baseFee * 0.85;
                category = "Pediatric (15% Discount)";
            } else {
                category = "Standard Adult Consultation";
            }

            // Autoboxing primitive double -> Double wrapper
            Double boxedFinalFee = Math.round(finalAmount * 100.0) / 100.0;
            return new WrapperDemoResult(birthYear, calculatedAge, baseFee, boxedFinalFee, category);
        } catch (NumberFormatException ex) {
            throw new InvalidHospitalDataException("WRAPPER_PARSE_ERROR",
                    "Please enter valid numbers for birth year (e.g. 1998) and fee (e.g. 500).");
        } finally {
            System.getLogger(OopDemoServiceImpl.class.getName())
                    .log(System.Logger.Level.DEBUG, "Wrapper/Autoboxing demonstration completed.");
        }
    }

    @Override
    public String verifyEnumStatusParsing(String rawStatus) {
        AppointmentStatus parsed = AppointmentStatus.parseFromInput(rawStatus);
        return "Parsed enum constant: " + parsed.name() + " (Display label: " + parsed.getDisplayName() + ")";
    }
}
