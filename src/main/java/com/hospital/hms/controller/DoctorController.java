package com.hospital.hms.controller;

import com.hospital.hms.exception.InvalidHospitalDataException;
import com.hospital.hms.model.Doctor;
import com.hospital.hms.service.DoctorService;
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

@Controller
@RequestMapping("/doctors")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping
    public String listDoctors(@RequestParam(value = "keyword", required = false) String keyword,
                              Model model) {
        model.addAttribute("activePage", "doctors");
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("doctors", doctorService.findAll(keyword));
        return "doctors/list";
    }

    @GetMapping("/new")
    public String showNewDoctorForm(Model model) {
        Doctor doctor = new Doctor();
        doctor.setDoctorCode(doctorService.generateNextDoctorCode());
        doctor.setAvailable(true);
        model.addAttribute("activePage", "doctors");
        model.addAttribute("doctor", doctor);
        return "doctors/form";
    }

    @PostMapping
    public String registerDoctor(@Valid @ModelAttribute("doctor") Doctor doctor,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("activePage", "doctors");
            return "doctors/form";
        }
        try {
            Doctor saved = doctorService.registerDoctor(doctor);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Doctor '" + saved.getFullName() + "' (" + saved.getDoctorCode() + ") added to directory.");
            return "redirect:/doctors";
        } catch (InvalidHospitalDataException ex) {
            model.addAttribute("activePage", "doctors");
            model.addAttribute("errorMessage", ex.getMessage());
            return "doctors/form";
        }
    }

    @GetMapping("/{id}")
    public String viewDoctor(@PathVariable Long id, Model model) {
        model.addAttribute("activePage", "doctors");
        model.addAttribute("doctor", doctorService.findById(id));
        return "doctors/detail";
    }

    @PostMapping("/{id}/toggle-availability")
    public String toggleAvailability(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Doctor updated = doctorService.toggleAvailability(id);
        redirectAttributes.addFlashAttribute("successMessage",
                updated.getFullName() + " is now marked as " + (updated.isAvailable() ? "Available" : "On Leave") + ".");
        return "redirect:/doctors";
    }
}
