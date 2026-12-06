package com.hospital.hms.controller;

import com.hospital.hms.model.AppointmentStatus;
import com.hospital.hms.service.AppointmentMonitorService;
import com.hospital.hms.service.AppointmentService;
import com.hospital.hms.service.DoctorService;
import com.hospital.hms.service.PatientService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final PatientService patientService;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;
    private final AppointmentMonitorService monitorService;

    public DashboardController(PatientService patientService,
                               DoctorService doctorService,
                               AppointmentService appointmentService,
                               AppointmentMonitorService monitorService) {
        this.patientService = patientService;
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
        this.monitorService = monitorService;
    }

    @GetMapping({"/", "/dashboard"})
    public String showDashboard(Model model) {
        model.addAttribute("activePage", "dashboard");
        model.addAttribute("patientCount", patientService.countPatients());
        model.addAttribute("doctorCount", doctorService.countDoctors());
        model.addAttribute("appointmentCount", appointmentService.countAppointments());
        model.addAttribute("bookedCount", appointmentService.countByStatus(AppointmentStatus.BOOKED));
        model.addAttribute("completedCount", appointmentService.countByStatus(AppointmentStatus.COMPLETED));
        model.addAttribute("cancelledCount", appointmentService.countByStatus(AppointmentStatus.CANCELLED));
        model.addAttribute("upcomingAppointments", appointmentService.findUpcomingBookedAppointments());
        model.addAttribute("threadName", monitorService.getThreadName());
        model.addAttribute("threadState", monitorService.getThreadState());
        model.addAttribute("threadAlive", monitorService.isThreadAlive());
        model.addAttribute("threadCycles", monitorService.getCycleCount());
        model.addAttribute("threadLogs", monitorService.getRecentLogs());
        return "dashboard";
    }
}
