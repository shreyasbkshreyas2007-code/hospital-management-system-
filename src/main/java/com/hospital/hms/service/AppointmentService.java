package com.hospital.hms.service;

import com.hospital.hms.dto.AppointmentForm;
import com.hospital.hms.model.Appointment;
import com.hospital.hms.model.AppointmentStatus;

import java.util.List;

public interface AppointmentService {

    List<Appointment> findAll(String keyword, String statusFilter);

    Appointment findById(Long id);

    Appointment bookAppointment(AppointmentForm form);

    Appointment updateStatus(Long id, String statusInput);

    Appointment cancelAppointment(Long id);

    long countAppointments();

    long countByStatus(AppointmentStatus status);

    List<Appointment> findUpcomingBookedAppointments();
}
