package com.hospital.hms.service.impl;

import com.hospital.hms.exception.InvalidHospitalDataException;
import com.hospital.hms.exception.ResourceNotFoundException;
import com.hospital.hms.model.Patient;
import com.hospital.hms.repository.PatientRepository;
import com.hospital.hms.service.HospitalValidationHelper;
import com.hospital.hms.service.PatientService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;

    public PatientServiceImpl(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Patient> findAll(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return patientRepository.findAllByOrderByIdDesc();
        }
        return patientRepository.searchPatients(keyword.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public Patient findById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", id));
    }

    @Override
    public Patient registerPatient(Patient patient) {
        validatePatientData(patient);

        String normalizedCode = patient.getPatientCode().trim().toUpperCase();
        patient.setPatientCode(normalizedCode);

        if (patientRepository.existsByPatientCodeIgnoreCase(normalizedCode)) {
            throw new InvalidHospitalDataException("DUPLICATE_PATIENT_ID",
                    "Patient ID '" + normalizedCode + "' is already registered.");
        }
        return patientRepository.save(patient);
    }

    @Override
    public Patient updatePatient(Long id, Patient updatedPatient) {
        Patient existing = findById(id);
        validatePatientData(updatedPatient);

        String normalizedCode = updatedPatient.getPatientCode().trim().toUpperCase();
        if (!existing.getPatientCode().equalsIgnoreCase(normalizedCode)
                && patientRepository.existsByPatientCodeIgnoreCase(normalizedCode)) {
            throw new InvalidHospitalDataException("DUPLICATE_PATIENT_ID",
                    "Another patient already uses Patient ID '" + normalizedCode + "'.");
        }

        existing.setPatientCode(normalizedCode);
        existing.setFullName(updatedPatient.getFullName().trim());
        existing.setDateOfBirth(updatedPatient.getDateOfBirth());
        existing.setGender(updatedPatient.getGender());
        existing.setPhone(updatedPatient.getPhone().trim());
        existing.setEmail(updatedPatient.getEmail().trim());
        existing.setAddress(updatedPatient.getAddress().trim());

        return patientRepository.save(existing);
    }

    @Override
    public void deletePatient(Long id) {
        Patient existing = findById(id);
        patientRepository.delete(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public long countPatients() {
        return patientRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public String generateNextPatientCode() {
        long nextNumber = 1001 + patientRepository.count();
        String candidate = "PAT-" + nextNumber;
        while (patientRepository.existsByPatientCodeIgnoreCase(candidate)) {
            nextNumber++;
            candidate = "PAT-" + nextNumber;
        }
        return candidate;
    }

    private void validatePatientData(Patient patient) {
        if (patient == null) {
            throw new InvalidHospitalDataException("Patient details must not be null.");
        }
        patient.setPatientCode(HospitalValidationHelper.requireNonBlank(patient.getPatientCode(), "Patient ID"));
        patient.setFullName(HospitalValidationHelper.requireNonBlank(patient.getFullName(), "Patient full name"));
        patient.setAddress(HospitalValidationHelper.requireNonBlank(patient.getAddress(), "Address"));
        HospitalValidationHelper.validateContactDetails(patient.getPhone(), patient.getEmail());

        if (patient.getDateOfBirth() == null) {
            throw new InvalidHospitalDataException("DOB_REQUIRED", "Date of birth is required.");
        }
        if (patient.getDateOfBirth().isAfter(LocalDate.now())) {
            throw new InvalidHospitalDataException("FUTURE_DOB",
                    "Date of birth cannot be in the future.");
        }
        if (patient.getGender() == null) {
            throw new InvalidHospitalDataException("GENDER_REQUIRED", "Gender selection is required.");
        }
    }
}
