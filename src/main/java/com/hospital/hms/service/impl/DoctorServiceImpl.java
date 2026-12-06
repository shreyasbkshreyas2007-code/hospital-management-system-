package com.hospital.hms.service.impl;

import com.hospital.hms.exception.InvalidHospitalDataException;
import com.hospital.hms.exception.ResourceNotFoundException;
import com.hospital.hms.model.Doctor;
import com.hospital.hms.repository.DoctorRepository;
import com.hospital.hms.service.DoctorService;
import com.hospital.hms.service.HospitalValidationHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;

    public DoctorServiceImpl(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Doctor> findAll(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return doctorRepository.findAllByOrderByDoctorCodeAsc();
        }
        return doctorRepository.searchDoctors(keyword.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Doctor> findAvailableDoctors() {
        return doctorRepository.findByAvailableTrueOrderByFullNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Doctor findById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", id));
    }

    @Override
    public Doctor registerDoctor(Doctor doctor) {
        if (doctor == null) {
            throw new InvalidHospitalDataException("Doctor details must not be null.");
        }
        String code = HospitalValidationHelper.requireNonBlank(doctor.getDoctorCode(), "Doctor ID").toUpperCase();
        doctor.setDoctorCode(code);
        doctor.setFullName(HospitalValidationHelper.requireNonBlank(doctor.getFullName(), "Doctor name"));
        doctor.setSpecialization(HospitalValidationHelper.requireNonBlank(doctor.getSpecialization(), "Specialization"));
        doctor.setAvailabilitySchedule(
                HospitalValidationHelper.requireNonBlank(doctor.getAvailabilitySchedule(), "Availability schedule"));
        HospitalValidationHelper.validateContactDetails(doctor.getPhone(), doctor.getEmail());

        if (doctorRepository.existsByDoctorCodeIgnoreCase(code)) {
            throw new InvalidHospitalDataException("DUPLICATE_DOCTOR_ID",
                    "Doctor ID '" + code + "' already exists.");
        }
        return doctorRepository.save(doctor);
    }

    @Override
    public Doctor toggleAvailability(Long id) {
        Doctor doctor = findById(id);
        doctor.setAvailable(!doctor.isAvailable());
        return doctorRepository.save(doctor);
    }

    @Override
    @Transactional(readOnly = true)
    public long countDoctors() {
        return doctorRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public String generateNextDoctorCode() {
        long nextNumber = 101 + doctorRepository.count();
        String candidate = "DOC-" + nextNumber;
        while (doctorRepository.existsByDoctorCodeIgnoreCase(candidate)) {
            nextNumber++;
            candidate = "DOC-" + nextNumber;
        }
        return candidate;
    }
}
