package com.hospital.hms.model;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Abstract base class representing a person in the hospital system.
 *
 * <p>OOP Concepts Demonstrated:
 * <ul>
 *     <li>Abstraction &amp; Inheritance: Common attributes (fullName, phone, email)
 *         are defined once and inherited by {@link Patient} and {@link Doctor}.</li>
 *     <li>Encapsulation: Private fields accessed only through public getters and setters.</li>
 *     <li>Polymorphism: Subclasses override {@link #getRoleLabel()} and
 *         {@link #getDisplaySummary()}.</li>
 * </ul>
 */
@MappedSuperclass
public abstract class Person {

    @NotBlank(message = "Full name is required")
    @Column(nullable = false, length = 120)
    private String fullName;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9+\\-\\s()]{7,20}$", message = "Phone number must be 7-20 valid characters")
    @Column(nullable = false, length = 25)
    private String phone;

    @NotBlank(message = "Email address is required")
    @Email(message = "Please enter a valid email address")
    @Column(nullable = false, length = 120)
    private String email;

    protected Person() {
    }

    protected Person(String fullName, String phone, String email) {
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Polymorphic method implemented by subclasses to identify their role.
     */
    public abstract String getRoleLabel();

    /**
     * Polymorphic summary method overridden by {@link Patient} and {@link Doctor}.
     */
    public String getDisplaySummary() {
        return getRoleLabel() + ": " + fullName + " (" + email + ", " + phone + ")";
    }
}
