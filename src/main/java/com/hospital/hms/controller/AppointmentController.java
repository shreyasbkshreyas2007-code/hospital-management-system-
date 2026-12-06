package com.hospital.hms.controller;

import com.hospital.hms.dto.AppointmentForm;
import com.hospital.hms.exception.InvalidHospitalDataException;
import com.hospital.hms.model.Appointment;
import com.hospital.hms.model.AppointmentStatus;
import com.hospital.hms.service.AppointmentService;
import com.hospital.hms.service.DoctorService;
import com.hospital.hms.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;

@Controller
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final PatientService patientService;
    private final DoctorService doctorService;

    public AppointmentController(AppointmentService appointmentService,
                                 PatientService patientService,
                                 DoctorService doctorService) {
        this.appointmentService = appointmentService;
        this.patientService = patientService;
        this.doctorService = doctorService;
    }

    @GetMapping
    public String listAppointments(@RequestParam(value = "keyword", required = false) String keyword,
                                   @RequestParam(value = "status", required = false) String status,
                                   Model model) {
        model.addAttribute("activePage", "appointments");
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("selectedStatus", status != null ? status : "ALL");
        model.addAttribute("statuses", AppointmentStatus.values());

        try {
            model.addAttribute("appointments", appointmentService.findAll(keyword, status));
        } catch (InvalidHospitalDataException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("appointments", appointmentService.findAll(keyword, "ALL"));
        }
        return "appointments/list";
    }

    @GetMapping("/new")
    public String showBookingForm(Model model) {
        AppointmentForm form = new AppointmentForm();
        form.setAppointmentDate(LocalDate.now().plusDays(1));
        form.setAppointmentTime(LocalTime.of(10, 0));
        form.setStatusInput(AppointmentStatus.BOOKED.name());

        populateBookingReferenceData(model, form);
        return "appointments/form";
    }

    @PostMapping
    public String bookAppointment(@Valid @ModelAttribute("appointmentForm") AppointmentForm form,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateBookingReferenceData(model, form);
            return "appointments/form";
        }

        try {
            Appointment booked = appointmentService.bookAppointment(form);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Appointment " + booked.getAppointmentCode() + " booked for "
                            + booked.getPatient().getFullName() + " with " + booked.getDoctor().getFullName() + ".");
            return "redirect:/appointments";
        } catch (InvalidHospitalDataException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateBookingReferenceData(model, form);
            return "appointments/form";
        }
    }

    @PostMapping("/{id}/status")
    public String updateAppointmentStatus(@PathVariable Long id,
                                          @RequestParam("statusInput") String statusInput,
                                          RedirectAttributes redirectAttributes) {
        try {
            Appointment updated = appointmentService.updateStatus(id, statusInput);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Appointment " + updated.getAppointmentCode()
                            + " status updated to " + updated.getStatus().getDisplayName() + ".");
        } catch (InvalidHospitalDataException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/appointments";
    }

    @PostMapping("/{id}/cancel")
    public String cancelAppointment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Appointment cancelled = appointmentService.cancelAppointment(id);
        redirectAttributes.addFlashAttribute("successMessage",
                "Appointment " + cancelled.getAppointmentCode() + " has been cancelled.");
        return "redirect:/appointments";
    }

    private void populateBookingReferenceData(Model model, AppointmentForm form) {
        model.addAttribute("activePage", "appointments");
        model.addAttribute("appointmentForm", form);
        model.addAttribute("patients", patientService.findAll(null));
        model.addAttribute("doctors", doctorService.findAll(null));
        model.addAttribute("statuses", AppointmentStatus.values());
    }
}
