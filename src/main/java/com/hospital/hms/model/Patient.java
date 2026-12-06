package com.hospital.hms.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a registered hospital patient.
 *
 * <p>OOP Concepts Demonstrated:
 * <ul>
 *     <li>Inheritance: Extends {@link Person} to inherit name, phone, and email.</li>
 *     <li>Encapsulation: All fields are private with explicit constructors, getters, and setters.</li>
 *     <li>Polymorphism: Overrides {@link #getRoleLabel()} and {@link #getDisplaySummary()}.</li>
 *     <li>Wrapper Classes &amp; Autoboxing: {@link #getAge()} returns an {@code Integer} wrapper.</li>
 * </ul>
 */
@Entity
@Table(name = "patients")
public class Patient extends Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Patient ID is required")
    @Column(nullable = false, unique = true, length = 30)
    private String patientCode;

    @NotNull(message = "Date of birth is required")
    @PastOrPresent(message = "Date of birth cannot be in the future")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(nullable = false)
    private LocalDate dateOfBirth;

    @NotNull(message = "Gender is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private Gender gender;

    @NotBlank(message = "Address is required")
    @Column(nullable = false, length = 255)
    private String address;

    @OneToMany(mappedBy = "patient", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Appointment> appointments = new ArrayList<>();

    public Patient() {
        super();
    }

    public Patient(String patientCode,
                   String fullName,
                   LocalDate dateOfBirth,
                   Gender gender,
                   String phone,
                   String email,
                   String address) {
        super(fullName, phone, email);
        this.patientCode = patientCode;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.address = address;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPatientCode() {
        return patientCode;
    }

    public void setPatientCode(String patientCode) {
        this.patientCode = patientCode;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }

    public void setAppointments(List<Appointment> appointments) {
        this.appointments = appointments;
    }

    /**
     * Calculates the patient's age in years using the {@link Integer} wrapper class.
     * Demonstrates autoboxing from primitive {@code int} to {@code Integer}.
     *
     * @return calculated age as an Integer, or null if dateOfBirth is unset
     */
    public Integer getAge() {
        if (dateOfBirth == null) {
            return null;
        }
        int years = Period.between(dateOfBirth, LocalDate.now()).getYears();
        // Autoboxing primitive int to Integer wrapper
        return years;
    }

    @Override
    public String getRoleLabel() {
        return "Patient";
    }

    @Override
    public String getDisplaySummary() {
        Integer ageWrapper = getAge();
        // Unboxing Integer wrapper inside arithmetic/display context
        int ageYears = (ageWrapper != null) ? ageWrapper : 0;
        return "Patient [" + patientCode + "] " + getFullName()
                + " | Age: " + ageYears
                + " | Gender: " + (gender != null ? gender.getDisplayName() : "N/A")
                + " | Phone: " + getPhone();
    }
}
