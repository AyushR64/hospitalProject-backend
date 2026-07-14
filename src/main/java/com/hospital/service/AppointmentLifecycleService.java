package com.hospital.service;

import com.hospital.model.Appointment;
import com.hospital.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class AppointmentLifecycleService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    /**
     * This method runs automatically in the background.
     * FixedRate is set to 60000 milliseconds (Every 1 minute).
     * For production, you could change this to a Cron expression like "0 0 * * * *" (Every hour).
     */
    @Scheduled(fixedRate = 60000)
    public void processAppointmentLifecycle() {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        // Fetch only active, unprocessed rows to optimize performance
        List<Appointment> activeAppointments = appointmentRepository.findAll();

        for (Appointment app : activeAppointments) {
            // Ignore states that are already at the end of their lifecycle
            if ("COMPLETED".equalsIgnoreCase(app.getStatus()) ||
                    "NO_SHOW".equalsIgnoreCase(app.getStatus()) ||
                    "CANCELLED".equalsIgnoreCase(app.getStatus())) {
                continue;
            }
            LocalDate appDate = LocalDate.parse(app.getAppointmentDate());
            LocalTime appTime = LocalTime.parse(app.getAppointmentTime());
            // Check if the appointment's date and time are in the past
            boolean isPastDate = appDate.isBefore(today);
            boolean isTodayButPastTime = appDate.isEqual(today) && appTime.isBefore(now);

            if (isPastDate || isTodayButPastTime) {
                String currentStatus = app.getStatus();

                if ("CONFIRMED".equalsIgnoreCase(currentStatus)) {
                    // Doctor accepted it, time has passed -> Successfully Completed!
                    app.setStatus("COMPLETED");
                } else if ("PENDING".equalsIgnoreCase(currentStatus)) {
                    // Doctor never accepted it or patient never showed up -> Marked as NO_SHOW
                    app.setStatus("NO_SHOW");
                }

                // Commit the state transition to MySQL
                appointmentRepository.save(app);
                System.out.println("Lifecycle Engine: Updated Appointment ID " + app.getId() + " to " + app.getStatus());
            }
        }
    }
}