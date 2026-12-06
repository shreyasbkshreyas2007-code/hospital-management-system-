package com.hospital.hms.controller;

import com.hospital.hms.exception.InvalidHospitalDataException;
import com.hospital.hms.model.Gender;
import com.hospital.hms.model.Patient;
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

@Controller
@RequestMapping("/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping
    public String listPatients(@RequestParam(value = "keyword", required = false) String keyword,
                               Model model) {
        model.addAttribute("activePage", "patients");
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("patients", patientService.findAll(keyword));
        return "patients/list";
    }

    @GetMapping("/new")
    public String showRegistrationForm(Model model) {
        Patient patient = new Patient();
        patient.setPatientCode(patientService.generateNextPatientCode());
        model.addAttribute("activePage", "patients");
        model.addAttribute("patient", patient);
        model.addAttribute("genders", Gender.values());
        model.addAttribute("editMode", false);
        return "patients/form";
    }

    @PostMapping
    public String registerPatient(@Valid @ModelAttribute("patient") Patient patient,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("activePage", "patients");
            model.addAttribute("genders", Gender.values());
            model.addAttribute("editMode", false);
            return "patients/form";
        }

        try {
            Patient saved = patientService.registerPatient(patient);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Patient '" + saved.getFullName() + "' (" + saved.getPatientCode() + ") registered successfully.");
            return "redirect:/patients";
        } catch (InvalidHospitalDataException ex) {
            model.addAttribute("activePage", "patients");
            model.addAttribute("genders", Gender.values());
            model.addAttribute("editMode", false);
            model.addAttribute("errorMessage", ex.getMessage());
            return "patients/form";
        }
    }

    @GetMapping("/{id}")
    public String viewPatient(@PathVariable Long id, Model model) {
        model.addAttribute("activePage", "patients");
        model.addAttribute("patient", patientService.findById(id));
        return "patients/detail";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("activePage", "patients");
        model.addAttribute("patient", patientService.findById(id));
        model.addAttribute("genders", Gender.values());
        model.addAttribute("editMode", true);
        return "patients/form";
    }

    @PostMapping("/{id}")
    public String updatePatient(@PathVariable Long id,
                                @Valid @ModelAttribute("patient") Patient patient,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            patient.setId(id);
            model.addAttribute("activePage", "patients");
            model.addAttribute("genders", Gender.values());
            model.addAttribute("editMode", true);
            return "patients/form";
        }

        try {
            Patient updated = patientService.updatePatient(id, patient);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Patient '" + updated.getFullName() + "' updated successfully.");
            return "redirect:/patients/" + updated.getId();
        } catch (InvalidHospitalDataException ex) {
            patient.setId(id);
            model.addAttribute("activePage", "patients");
            model.addAttribute("genders", Gender.values());
            model.addAttribute("editMode", true);
            model.addAttribute("errorMessage", ex.getMessage());
            return "patients/form";
        }
    }

    @GetMapping("/{id}/delete-confirm")
    public String confirmDelete(@PathVariable Long id, Model model) {
        model.addAttribute("activePage", "patients");
        model.addAttribute("patient", patientService.findById(id));
        return "patients/delete-confirm";
    }

    @PostMapping("/{id}/delete")
    public String deletePatient(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Patient patient = patientService.findById(id);
        patientService.deletePatient(id);
        redirectAttributes.addFlashAttribute("successMessage",
                "Patient '" + patient.getFullName() + "' (" + patient.getPatientCode() + ") deleted.");
        return "redirect:/patients";
    }
}
