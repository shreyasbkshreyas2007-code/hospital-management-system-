package com.hospital.hms.service;

import com.hospital.hms.repository.AppointmentRepository;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Spring-managed lifecycle wrapper that creates and starts {@link AppointmentMonitorThread}.
 */
@Service
public class AppointmentMonitorService {

    private final AppointmentMonitorThread monitorThread;

    public AppointmentMonitorService(AppointmentRepository appointmentRepository) {
        this.monitorThread = new AppointmentMonitorThread(
                "HMS-Appointment-Reminder-Thread",
                appointmentRepository,
                15_000L
        );
    }

    @PostConstruct
    public void startMonitoring() {
        // Start the Thread subclass
        monitorThread.start();
    }

    @PreDestroy
    public void stopMonitoring() {
        monitorThread.stopMonitor();
    }

    public String getThreadName() {
        return monitorThread.getName();
    }

    public String getThreadState() {
        return monitorThread.getState().name();
    }

    public boolean isThreadAlive() {
        return monitorThread.isAlive();
    }

    public int getCycleCount() {
        return monitorThread.getCycleCount();
    }

    public List<String> getRecentLogs() {
        return monitorThread.getRecentLogs();
    }
}
