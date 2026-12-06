package com.hospital.hms.config;

import com.hospital.hms.model.Appointment;
import com.hospital.hms.model.AppointmentStatus;
import com.hospital.hms.model.Doctor;
import com.hospital.hms.model.Gender;
import com.hospital.hms.model.Patient;
import com.hospital.hms.repository.AppointmentRepository;
import com.hospital.hms.repository.DoctorRepository;
import com.hospital.hms.repository.PatientRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Seeds fictional sample records into the embedded H2 database on application startup
 * so the system is immediately ready for classroom demonstrations.
 */
@Component
public class SampleDataInitializer implements CommandLineRunner {

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;

    public SampleDataInitializer(PatientRepository patientRepository,
                                 DoctorRepository doctorRepository,
                                 AppointmentRepository appointmentRepository) {
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    public void run(String... args) {
        if (patientRepository.count() > 0 || doctorRepository.count() > 0) {
            return;
        }

        Patient p1 = new Patient("PAT-1001", "Aarav Sharma", LocalDate.of(1996, 4, 18),
                Gender.MALE, "+91-98100-11223", "aarav.sharma@example.org",
                "14 Lotus Enclave, Sector 12, Pune");
        Patient p2 = new Patient("PAT-1002", "Priya Nair", LocalDate.of(1989, 9, 25),
                Gender.FEMALE, "+91-98200-22334", "priya.nair@example.org",
                "22 Palm Grove Road, Kochi");
        Patient p3 = new Patient("PAT-1003", "Rohan Kulkarni", LocalDate.of(1962, 11, 3),
                Gender.MALE, "+91-98300-33445", "rohan.kulkarni@example.org",
                "8 Parkview Residency, Nagpur");
        Patient p4 = new Patient("PAT-1004", "Meera Iyer", LocalDate.of(2016, 2, 14),
                Gender.FEMALE, "+91-98400-44556", "meera.iyer@example.org",
                "56 Lakeview Avenue, Bengaluru");
        Patient p5 = new Patient("PAT-1005", "Kabir Verma", LocalDate.of(2001, 7, 9),
                Gender.MALE, "+91-98500-55667", "kabir.verma@example.org",
                "31 Cedar Street, Jaipur");

        patientRepository.saveAll(List.of(p1, p2, p3, p4, p5));

        Doctor d1 = new Doctor("DOC-101", "Dr. Ananya Rao", "Cardiology",
                "+91-90001-10101", "ananya.rao@citycare.example.org",
                "Mon - Fri, 09:00 AM - 03:00 PM", true);
        Doctor d2 = new Doctor("DOC-102", "Dr. Vikram Patel", "Neurology",
                "+91-90001-10202", "vikram.patel@citycare.example.org",
                "Mon - Sat, 10:00 AM - 04:00 PM", true);
        Doctor d3 = new Doctor("DOC-103", "Dr. Sneha Menon", "Pediatrics",
                "+91-90001-10303", "sneha.menon@citycare.example.org",
                "Tue - Sat, 09:30 AM - 02:30 PM", true);
        Doctor d4 = new Doctor("DOC-104", "Dr. Arjun Deshmukh", "Orthopedics",
                "+91-90001-10404", "arjun.deshmukh@citycare.example.org",
                "Mon - Thu, 11:00 AM - 05:00 PM", false);

        doctorRepository.saveAll(List.of(d1, d2, d3, d4));

        LocalDate today = LocalDate.now();
        Appointment a1 = new Appointment("APT-5001", p1, d1, today.plusDays(1),
                LocalTime.of(10, 30), "Routine annual cardiac checkup", AppointmentStatus.BOOKED);
        Appointment a2 = new Appointment("APT-5002", p2, d2, today.plusDays(2),
                LocalTime.of(11, 15), "Persistent migraine follow-up", AppointmentStatus.BOOKED);
        Appointment a3 = new Appointment("APT-5003", p4, d3, today,
                LocalTime.of(16, 0), "Seasonal immunization consultation", AppointmentStatus.BOOKED);
        Appointment a4 = new Appointment("APT-5004", p3, d1, today.plusDays(3),
                LocalTime.of(9, 45), "Blood pressure review", AppointmentStatus.COMPLETED);
        Appointment a5 = new Appointment("APT-5005", p5, d4, today.plusDays(4),
                LocalTime.of(14, 0), "Knee sprain physiotherapy assessment", AppointmentStatus.CANCELLED);

        appointmentRepository.saveAll(List.of(a1, a2, a3, a4, a5));
    }
}
