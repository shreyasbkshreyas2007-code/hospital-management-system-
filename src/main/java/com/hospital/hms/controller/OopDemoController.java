package com.hospital.hms.controller;

import com.hospital.hms.dto.WrapperDemoResult;
import com.hospital.hms.exception.InvalidHospitalDataException;
import com.hospital.hms.service.AppointmentMonitorService;
import com.hospital.hms.service.OopDemoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/oop-demo")
public class OopDemoController {

    private final OopDemoService oopDemoService;
    private final AppointmentMonitorService monitorService;

    public OopDemoController(OopDemoService oopDemoService,
                             AppointmentMonitorService monitorService) {
        this.oopDemoService = oopDemoService;
        this.monitorService = monitorService;
    }

    @GetMapping
    public String showOopShowcase(Model model) {
        populateCommonAttributes(model);
        model.addAttribute("birthYearInput", "1995");
        model.addAttribute("baseFeeInput", "500");
        model.addAttribute("statusInput", "BOOKED");
        return "oop-demo";
    }

    @PostMapping("/resize")
    public String resizePanel(@RequestParam("width") String width,
                              @RequestParam("height") String height,
                              Model model) {
        populateCommonAttributes(model);
        model.addAttribute("birthYearInput", "1995");
        model.addAttribute("baseFeeInput", "500");
        model.addAttribute("statusInput", "BOOKED");

        try {
            oopDemoService.resizePanel(width, height);
            model.addAttribute("resizeSuccess",
                    "ClinicNoticePanel resized via Resizable interface to "
                            + oopDemoService.getCurrentPanel().getWidth() + "px × "
                            + oopDemoService.getCurrentPanel().getHeight() + "px.");
        } catch (InvalidHospitalDataException ex) {
            model.addAttribute("resizeError", "[" + ex.getErrorCode() + "] " + ex.getMessage());
        }
        return "oop-demo";
    }

    @PostMapping("/wrapper")
    public String runWrapperDemo(@RequestParam("birthYear") String birthYear,
                                 @RequestParam("baseFee") String baseFee,
                                 Model model) {
        populateCommonAttributes(model);
        model.addAttribute("birthYearInput", birthYear);
        model.addAttribute("baseFeeInput", baseFee);
        model.addAttribute("statusInput", "BOOKED");

        try {
            WrapperDemoResult result = oopDemoService.calculateAgeAndConsultationFee(birthYear, baseFee);
            model.addAttribute("wrapperResult", result);
        } catch (InvalidHospitalDataException ex) {
            model.addAttribute("wrapperError", "[" + ex.getErrorCode() + "] " + ex.getMessage());
        }
        return "oop-demo";
    }

    @PostMapping("/status-parse")
    public String testEnumParsing(@RequestParam("rawStatus") String rawStatus, Model model) {
        populateCommonAttributes(model);
        model.addAttribute("birthYearInput", "1995");
        model.addAttribute("baseFeeInput", "500");
        model.addAttribute("statusInput", rawStatus);

        try {
            String message = oopDemoService.verifyEnumStatusParsing(rawStatus);
            model.addAttribute("enumSuccess", message);
        } catch (InvalidHospitalDataException ex) {
            model.addAttribute("enumError", "[" + ex.getErrorCode() + "] " + ex.getMessage());
        }
        return "oop-demo";
    }

    private void populateCommonAttributes(Model model) {
        model.addAttribute("activePage", "oop-demo");
        model.addAttribute("polymorphicPeople", oopDemoService.getPolymorphicDirectory());
        model.addAttribute("panel", oopDemoService.getCurrentPanel());
        model.addAttribute("threadName", monitorService.getThreadName());
        model.addAttribute("threadState", monitorService.getThreadState());
        model.addAttribute("threadAlive", monitorService.isThreadAlive());
        model.addAttribute("threadCycles", monitorService.getCycleCount());
        model.addAttribute("threadLogs", monitorService.getRecentLogs());
    }
}
