package com.hospital.hms.service;

import com.hospital.hms.model.Patient;

import java.util.List;

public interface PatientService {

    List<Patient> findAll(String keyword);

    Patient findById(Long id);

    Patient registerPatient(Patient patient);

    Patient updatePatient(Long id, Patient updatedPatient);

    void deletePatient(Long id);

    long countPatients();

    String generateNextPatientCode();
}
