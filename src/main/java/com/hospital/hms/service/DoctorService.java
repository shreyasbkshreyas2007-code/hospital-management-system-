package com.hospital.hms.service;

import com.hospital.hms.model.Doctor;

import java.util.List;

public interface DoctorService {

    List<Doctor> findAll(String keyword);

    List<Doctor> findAvailableDoctors();

    Doctor findById(Long id);

    Doctor registerDoctor(Doctor doctor);

    Doctor toggleAvailability(Long id);

    long countDoctors();

    String generateNextDoctorCode();
}
