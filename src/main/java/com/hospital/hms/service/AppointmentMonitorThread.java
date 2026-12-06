package com.hospital.hms.service;

import com.hospital.hms.model.Appointment;
import com.hospital.hms.model.AppointmentStatus;
import com.hospital.hms.repository.AppointmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Custom background thread demonstrating Java Multithreading by extending {@link Thread}.
 *
 * <p>OOP Concept Demonstrated:
 * <ul>
 *     <li>Thread subclassing: {@code extends Thread}.</li>
 *     <li>Constructor chaining: calls {@code super(threadName)} in its constructor.</li>
 *     <li>Lifecycle management: started via {@code start()} and stopped cleanly via interrupt.</li>
 * </ul>
 */
public class AppointmentMonitorThread extends Thread {

    private static final Logger log = LoggerFactory.getLogger(AppointmentMonitorThread.class);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final int MAX_LOG_ENTRIES = 8;

    private final AppointmentRepository appointmentRepository;
    private final long intervalMillis;
    private final AtomicBoolean running = new AtomicBoolean(true);
    private final AtomicInteger cycleCount = new AtomicInteger(0);
    private final CopyOnWriteArrayList<String> recentLogs = new CopyOnWriteArrayList<>();

    public AppointmentMonitorThread(String threadName,
                                    AppointmentRepository appointmentRepository,
                                    long intervalMillis) {
        // Call Thread(String name) constructor via super(...)
        super(threadName);
        this.appointmentRepository = appointmentRepository;
        this.intervalMillis = intervalMillis;
        setDaemon(true);
    }

    @Override
    public void run() {
        recordLog("Monitor thread '" + getName() + "' started.");
        while (running.get() && !isInterrupted()) {
            try {
                int cycle = cycleCount.incrementAndGet();
                LocalDate today = LocalDate.now();
                List<Appointment> upcoming = appointmentRepository
                        .findByStatusAndAppointmentDateBetweenOrderByAppointmentDateAscAppointmentTimeAsc(
                                AppointmentStatus.BOOKED,
                                today,
                                today.plusDays(1));

                String entry = String.format("Cycle #%d: Checked H2 appointments — %d upcoming BOOKED visit(s) within 24h.",
                        cycle, upcoming.size());
                recordLog(entry);
                log.debug("[{}] {}", getName(), entry);

                Thread.sleep(intervalMillis);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                recordLog("Monitor thread '" + getName() + "' interrupted and shutting down.");
                break;
            } catch (Exception ex) {
                recordLog("Monitor warning: " + ex.getMessage());
            }
        }
    }

    public void stopMonitor() {
        running.set(false);
        interrupt();
    }

    public int getCycleCount() {
        return cycleCount.get();
    }

    public List<String> getRecentLogs() {
        List<String> copy = new ArrayList<>(recentLogs);
        Collections.reverse(copy);
        return copy;
    }

    private void recordLog(String message) {
        String timestamped = "[" + LocalTime.now().format(TIME_FORMATTER) + "] " + message;
        recentLogs.add(timestamped);
        while (recentLogs.size() > MAX_LOG_ENTRIES) {
            recentLogs.remove(0);
        }
    }
}
