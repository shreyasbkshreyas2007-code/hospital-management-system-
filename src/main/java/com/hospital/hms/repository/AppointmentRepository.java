package com.hospital.hms.repository;

import com.hospital.hms.model.Appointment;
import com.hospital.hms.model.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findAllByOrderByAppointmentDateAscAppointmentTimeAsc();

    List<Appointment> findByStatusOrderByAppointmentDateAscAppointmentTimeAsc(AppointmentStatus status);

    long countByStatus(AppointmentStatus status);

    List<Appointment> findByStatusAndAppointmentDateBetweenOrderByAppointmentDateAscAppointmentTimeAsc(
            AppointmentStatus status,
            LocalDate startDate,
            LocalDate endDate);

    @Query("SELECT a FROM Appointment a WHERE "
            + "(:status IS NULL OR a.status = :status) AND "
            + "(:keyword IS NULL OR :keyword = '' OR "
            + "LOWER(a.patient.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR "
            + "LOWER(a.patient.patientCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR "
            + "LOWER(a.doctor.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR "
            + "LOWER(a.appointmentCode) LIKE LOWER(CONCAT('%', :keyword, '%'))) "
            + "ORDER BY a.appointmentDate ASC, a.appointmentTime ASC")
    List<Appointment> searchAppointments(@Param("keyword") String keyword,
                                         @Param("status") AppointmentStatus status);
}
