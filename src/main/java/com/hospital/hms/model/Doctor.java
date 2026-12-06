package com.hospital.hms.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a hospital doctor.
 *
 * <p>OOP Concepts Demonstrated:
 * <ul>
 *     <li>Inheritance: Extends {@link Person}.</li>
 *     <li>Polymorphism: Overrides {@link #getRoleLabel()} and {@link #getDisplaySummary()}.</li>
 *     <li>Encapsulation: Private fields with getters and setters.</li>
 * </ul>
 */
@Entity
@Table(name = "doctors")
public class Doctor extends Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Doctor ID is required")
    @Column(nullable = false, unique = true, length = 30)
    private String doctorCode;

    @NotBlank(message = "Specialization is required")
    @Column(nullable = false, length = 100)
    private String specialization;

    @NotBlank(message = "Availability schedule is required")
    @Column(nullable = false, length = 120)
    private String availabilitySchedule;

    @Column(nullable = false)
    private boolean available = true;

    @OneToMany(mappedBy = "doctor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Appointment> appointments = new ArrayList<>();

    public Doctor() {
        super();
    }

    public Doctor(String doctorCode,
                  String fullName,
                  String specialization,
                  String phone,
                  String email,
                  String availabilitySchedule,
                  boolean available) {
        super(fullName, phone, email);
        this.doctorCode = doctorCode;
        this.specialization = specialization;
        this.availabilitySchedule = availabilitySchedule;
        this.available = available;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDoctorCode() {
        return doctorCode;
    }

    public void setDoctorCode(String doctorCode) {
        this.doctorCode = doctorCode;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getAvailabilitySchedule() {
        return availabilitySchedule;
    }

    public void setAvailabilitySchedule(String availabilitySchedule) {
        this.availabilitySchedule = availabilitySchedule;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }

    public void setAppointments(List<Appointment> appointments) {
        this.appointments = appointments;
    }

    @Override
    public String getRoleLabel() {
        return "Doctor";
    }

    @Override
    public String getDisplaySummary() {
        String statusText = available ? "Available" : "On Leave";
        return "Doctor [" + doctorCode + "] " + getFullName()
                + " | Specialization: " + specialization
                + " | Schedule: " + availabilitySchedule
                + " (" + statusText + ")";
    }
}
