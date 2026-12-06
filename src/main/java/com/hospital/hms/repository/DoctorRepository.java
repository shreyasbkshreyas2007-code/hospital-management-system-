package com.hospital.hms.repository;

import com.hospital.hms.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    boolean existsByDoctorCodeIgnoreCase(String doctorCode);

    List<Doctor> findAllByOrderByDoctorCodeAsc();

    List<Doctor> findByAvailableTrueOrderByFullNameAsc();

    @Query("SELECT d FROM Doctor d WHERE "
            + "LOWER(d.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR "
            + "LOWER(d.doctorCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR "
            + "LOWER(d.specialization) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "ORDER BY d.doctorCode ASC")
    List<Doctor> searchDoctors(@Param("keyword") String keyword);
}
