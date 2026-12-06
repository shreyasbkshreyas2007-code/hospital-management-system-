package com.hospital.hms.repository;

import com.hospital.hms.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    boolean existsByPatientCodeIgnoreCase(String patientCode);

    Optional<Patient> findByPatientCodeIgnoreCase(String patientCode);

    List<Patient> findAllByOrderByIdDesc();

    @Query("SELECT p FROM Patient p WHERE "
            + "LOWER(p.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR "
            + "LOWER(p.patientCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR "
            + "LOWER(p.phone) LIKE LOWER(CONCAT('%', :keyword, '%')) OR "
            + "LOWER(p.email) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "ORDER BY p.id DESC")
    List<Patient> searchPatients(@Param("keyword") String keyword);
}
