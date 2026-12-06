package com.hospital.hms.service;

import com.hospital.hms.dto.AppointmentForm;
import com.hospital.hms.dto.WrapperDemoResult;
import com.hospital.hms.exception.InvalidHospitalDataException;
import com.hospital.hms.model.Appointment;
import com.hospital.hms.model.AppointmentStatus;
import com.hospital.hms.model.ClinicNoticePanel;
import com.hospital.hms.model.Doctor;
import com.hospital.hms.model.Gender;
import com.hospital.hms.model.Patient;
import com.hospital.hms.model.Person;
import com.hospital.hms.model.Resizable;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class HospitalManagementServiceTest {

    @Autowired
    private PatientService patientService;

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private OopDemoService oopDemoService;

    @Test
    void registersAndUpdatesPatientWithValidation() {
        Patient patient = new Patient(
                "PAT-9001",
                "Neha Kapoor",
                LocalDate.of(1994, 5, 12),
                Gender.FEMALE,
                "+91-98765-43210",
                "neha.kapoor@example.org",
                "42 Residency Road, Pune"
        );

        Patient saved = patientService.registerPatient(patient);
        assertNotNull(saved.getId());
        assertEquals("PAT-9001", saved.getPatientCode());
        assertTrue(saved.getAge() >= 25);

        saved.setPhone("+91-98765-00000");
        Patient updated = patientService.updatePatient(saved.getId(), saved);
        assertEquals("+91-98765-00000", updated.getPhone());
    }

    @Test
    void rejectsDuplicatePatientIdAndPastAppointmentDate() {
        Patient duplicate = new Patient(
                "PAT-1001",
                "Duplicate Person",
                LocalDate.of(1990, 1, 1),
                Gender.OTHER,
                "+91-99999-11111",
                "dup@example.org",
                "10 Test Street"
        );
        assertThrows(InvalidHospitalDataException.class, () -> patientService.registerPatient(duplicate));

        Patient existingPatient = patientService.findAll("PAT-1001").get(0);
        Doctor availableDoctor = doctorService.findAvailableDoctors().get(0);

        AppointmentForm pastForm = new AppointmentForm();
        pastForm.setPatientId(existingPatient.getId());
        pastForm.setDoctorId(availableDoctor.getId());
        pastForm.setAppointmentDate(LocalDate.now().minusDays(1));
        pastForm.setAppointmentTime(LocalTime.of(10, 0));
        pastForm.setReason("Past date test");
        pastForm.setStatusInput("BOOKED");

        assertThrows(InvalidHospitalDataException.class, () -> appointmentService.bookAppointment(pastForm));
    }

    @Test
    void booksAppointmentAndUpdatesStatusUsingEnumValueOf() {
        Patient patient = patientService.findAll("PAT-1001").get(0);
        Doctor doctor = doctorService.findAvailableDoctors().get(0);

        AppointmentForm form = new AppointmentForm();
        form.setPatientId(patient.getId());
        form.setDoctorId(doctor.getId());
        form.setAppointmentDate(LocalDate.now().plusDays(5));
        form.setAppointmentTime(LocalTime.of(11, 30));
        form.setReason("Follow-up consultation");
        form.setStatusInput("booked");

        Appointment booked = appointmentService.bookAppointment(form);
        assertEquals(AppointmentStatus.BOOKED, booked.getStatus());

        Appointment completed = appointmentService.updateStatus(booked.getId(), "COMPLETED");
        assertEquals(AppointmentStatus.COMPLETED, completed.getStatus());

        assertThrows(InvalidHospitalDataException.class,
                () -> appointmentService.updateStatus(booked.getId(), "INVALID_STATE"));
    }

    @Test
    void demonstratesPolymorphismResizableAndWrappers() {
        List<Person> directory = oopDemoService.getPolymorphicDirectory();
        assertTrue(directory.size() >= 9);
        assertTrue(directory.stream().anyMatch(p -> "Patient".equals(p.getRoleLabel())));
        assertTrue(directory.stream().anyMatch(p -> "Doctor".equals(p.getRoleLabel())));

        Resizable panel = new ClinicNoticePanel();
        panel.resizeWidth(400);
        panel.resizeHeight(250);
        assertEquals(400, ((ClinicNoticePanel) panel).getWidth());
        assertEquals(250, ((ClinicNoticePanel) panel).getHeight());
        assertThrows(InvalidHospitalDataException.class, () -> panel.resizeWidth(50));

        WrapperDemoResult result = oopDemoService.calculateAgeAndConsultationFee("1960", "1000");
        assertTrue(result.getCalculatedAge() >= 60);
        assertEquals(800.0, result.getFinalFee());
    }
}
