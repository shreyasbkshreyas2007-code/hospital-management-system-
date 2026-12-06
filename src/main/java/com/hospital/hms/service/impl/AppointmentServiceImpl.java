package com.hospital.hms.service.impl;

import com.hospital.hms.dto.AppointmentForm;
import com.hospital.hms.exception.InvalidHospitalDataException;
import com.hospital.hms.exception.ResourceNotFoundException;
import com.hospital.hms.model.Appointment;
import com.hospital.hms.model.AppointmentStatus;
import com.hospital.hms.model.Doctor;
import com.hospital.hms.model.Patient;
import com.hospital.hms.repository.AppointmentRepository;
import com.hospital.hms.repository.DoctorRepository;
import com.hospital.hms.repository.PatientRepository;
import com.hospital.hms.service.AppointmentService;
import com.hospital.hms.service.HospitalValidationHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public AppointmentServiceImpl(AppointmentRepository appointmentRepository,
                                  PatientRepository patientRepository,
                                  DoctorRepository doctorRepository) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Appointment> findAll(String keyword, String statusFilter) {
        AppointmentStatus parsedStatus = null;
        if (statusFilter != null && !statusFilter.trim().isEmpty() && !"ALL".equalsIgnoreCase(statusFilter.trim())) {
            parsedStatus = AppointmentStatus.parseFromInput(statusFilter);
        }
        String cleanKeyword = (keyword == null) ? "" : keyword.trim();
        return appointmentRepository.searchAppointments(cleanKeyword, parsedStatus);
    }

    @Override
    @Transactional(readOnly = true)
    public Appointment findById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", id));
    }

    @Override
    public Appointment bookAppointment(AppointmentForm form) {
        if (form == null) {
            throw new InvalidHospitalDataException("Appointment details cannot be empty.");
        }
        if (form.getPatientId() == null) {
            throw new InvalidHospitalDataException("PATIENT_REQUIRED", "Please select a patient.");
        }
        if (form.getDoctorId() == null) {
            throw new InvalidHospitalDataException("DOCTOR_REQUIRED", "Please select a doctor.");
        }
        if (form.getAppointmentDate() == null || form.getAppointmentTime() == null) {
            throw new InvalidHospitalDataException("DATE_TIME_REQUIRED",
                    "Both appointment date and appointment time are required.");
        }

        // Prevent booking appointments in the past
        LocalDateTime requestedDateTime = LocalDateTime.of(form.getAppointmentDate(), form.getAppointmentTime());
        if (requestedDateTime.isBefore(LocalDateTime.now())) {
            throw new InvalidHospitalDataException("PAST_APPOINTMENT",
                    "Appointment date and time cannot be in the past.");
        }

        String reason = HospitalValidationHelper.requireNonBlank(form.getReason(), "Reason for visit");
        AppointmentStatus status = AppointmentStatus.parseFromInput(
                form.getStatusInput() == null || form.getStatusInput().isBlank() ? "BOOKED" : form.getStatusInput());

        Patient patient = patientRepository.findById(form.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", form.getPatientId()));
        Doctor doctor = doctorRepository.findById(form.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", form.getDoctorId()));

        if (!doctor.isAvailable()) {
            throw new InvalidHospitalDataException("DOCTOR_UNAVAILABLE",
                    "Dr. " + doctor.getFullName() + " is currently marked as On Leave and cannot accept bookings.");
        }

        String code = generateNextAppointmentCode();
        Appointment appointment = new Appointment(
                code,
                patient,
                doctor,
                form.getAppointmentDate(),
                form.getAppointmentTime(),
                reason,
                status
        );

        return appointmentRepository.save(appointment);
    }

    @Override
    public Appointment updateStatus(Long id, String statusInput) {
        Appointment appointment = findById(id);
        // Uses AppointmentStatus.valueOf(...) internally with try-catch-throw-finally
        AppointmentStatus newStatus = AppointmentStatus.parseFromInput(statusInput);
        appointment.setStatus(newStatus);
        return appointmentRepository.save(appointment);
    }

    @Override
    public Appointment cancelAppointment(Long id) {
        Appointment appointment = findById(id);
        appointment.setStatus(AppointmentStatus.CANCELLED);
        return appointmentRepository.save(appointment);
    }

    @Override
    @Transactional(readOnly = true)
    public long countAppointments() {
        return appointmentRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatus(AppointmentStatus status) {
        return appointmentRepository.countByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Appointment> findUpcomingBookedAppointments() {
        LocalDate today = LocalDate.now();
        return appointmentRepository.findByStatusAndAppointmentDateBetweenOrderByAppointmentDateAscAppointmentTimeAsc(
                AppointmentStatus.BOOKED,
                today,
                today.plusDays(7)
        );
    }

    private String generateNextAppointmentCode() {
        long nextNumber = 5001 + appointmentRepository.count();
        return "APT-" + nextNumber;
    }
}
