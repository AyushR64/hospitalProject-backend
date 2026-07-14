package com.hospital.controller;

import com.hospital.model.Appointment;
import com.hospital.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.Set;
import com.hospital.model.Doctor;
import com.hospital.repository.DoctorRepository;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "http://localhost:5173")
public class AppointmentController {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private com.hospital.service.EmailService emailService;

    @PostMapping("/book")
    public ResponseEntity<?> bookAppointment(@RequestBody Appointment appointment) {

        if (appointment.getUser() == null || appointment.getUser().getId() == null) {
            return ResponseEntity.status(401).body("Error: You must be logged in to book.");
        }

        // --- FIXED: Define which appointment statuses block a new booking ---
        // A patient cannot rebook only if their current appointment is still actively PENDING or CONFIRMED.
        java.util.List<String> blockingStatuses = java.util.Arrays.asList("PENDING", "CONFIRMED");

        boolean hasActiveBooking = appointmentRepository.existsByUserIdAndDoctorIdAndStatusIn(
                appointment.getUser().getId(),
                appointment.getDoctor().getId(),
                blockingStatuses
        );

        if (hasActiveBooking) {
            return ResponseEntity.status(400).body("Error: You already have an active or pending appointment scheduled with this specialist.");
        }
        // -------------------------------------------------------------------

        // 2. Check for double booking at the exact date/time slot
        boolean isSlotTaken = appointmentRepository.existsByDoctorIdAndAppointmentDateAndAppointmentTime(
                appointment.getDoctor().getId(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime()
        );

        if (isSlotTaken) {
            return ResponseEntity.status(409).body("Error: Sorry, this time slot has already been booked by another patient.");
        }

        try {
            // 3. Save it!
            return ResponseEntity.ok(appointmentRepository.save(appointment));
        } catch (Exception e) {
            return ResponseEntity.status(409).body("Error: Database blocked double-booking. Slot is taken.");
        }
    }

    // Fetch all appointments for a specific patient
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserAppointments(@PathVariable Long userId) {
        // Note: Make sure your AppointmentRepository has a 'findByUserId(Long userId)' method!
        return ResponseEntity.ok(appointmentRepository.findByUserId(userId));
    }

    @GetMapping("/doctor/{userId}")
    public List<Appointment> getDoctorAppointments(@PathVariable Long userId) {
        return appointmentRepository.findByDoctorUserId(userId);
    }

    @GetMapping("/available-slots")
    public ResponseEntity<?> getAvailableSlots(
            @RequestParam Long doctorId,
            @RequestParam String date) {

// --- DEFENSIVE PROGRAMMING: Catch bad dates before they crash the app ---
        LocalDate requestedDate;
        try {
            requestedDate = LocalDate.parse(date);
        } catch (java.time.format.DateTimeParseException e) {
            return ResponseEntity.badRequest().body("Invalid date format provided. Please select a valid date.");
        }        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        if (requestedDate.isBefore(today)) {
            return ResponseEntity.badRequest().body("Cannot book in the past.");
        }

        // 1. Fetch the actual Doctor object to get their specific schedule rules
        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null) return ResponseEntity.badRequest().body("Doctor not found.");

        // 2. HOLIDAY CHECK: Return a specific status message so React knows they are away
        if (doctor.getHolidays() != null && doctor.getHolidays().contains(date)) {
            return ResponseEntity.badRequest().body("Doctor is away on holiday.");
        }

        List<Appointment> dailyAppointments = appointmentRepository.findByDoctorIdAndAppointmentDate(doctorId, date);
        Set<String> bookedTimes = dailyAppointments.stream()
                .filter(app -> !"CANCELLED".equalsIgnoreCase(app.getStatus()))
                .map(app -> app.getAppointmentTime().substring(0, 5))
                .collect(Collectors.toSet());


        String startStr = (doctor.getLunchStartTime() != null) ? doctor.getLunchStartTime() : "13:00";
        String endStr = (doctor.getLunchEndTime() != null) ? doctor.getLunchEndTime() : "14:00";

        LocalTime lunchStart = LocalTime.parse(startStr);
        LocalTime lunchEnd = LocalTime.parse(endStr);

        List<String> availableSlots = new ArrayList<>();
        LocalTime slotTime = LocalTime.of(9, 0);
        LocalTime endTime = LocalTime.of(17, 0);

        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        while (slotTime.isBefore(endTime)) {
            String timeString = slotTime.format(timeFormatter);

            boolean isPastSlot = requestedDate.isEqual(today) && slotTime.isBefore(now);
            boolean isBooked = bookedTimes.contains(timeString);

            // 3. LUNCH BREAK CHECK: Does this slot fall inside the lunch window?
            boolean isDuringLunch = !slotTime.isBefore(lunchStart) && slotTime.isBefore(lunchEnd);

            // If it passes ALL filters, it's a valid slot!
            if (!isPastSlot && !isBooked && !isDuringLunch) {
                availableSlots.add(timeString);
            }

            slotTime = slotTime.plusMinutes(30);
        }

        return ResponseEntity.ok(availableSlots);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Appointment statusUpdate) {
        Appointment appointment = appointmentRepository.findById(id).orElse(null);

        if (appointment != null) {
            // 1. Save the new status
            appointment.setStatus(statusUpdate.getStatus());
            appointmentRepository.save(appointment);

            // 2. SEND THE AUTOMATED EMAIL
            // (Assuming your User model has a getEmail() method)
            try {
                emailService.sendAppointmentStatusEmail(
                        appointment.getUser().getEmail(),
                        appointment.getUser().getFullName(),
                        appointment.getDoctor().getName(),
                        appointment.getAppointmentDate(),
                        appointment.getAppointmentTime(),
                        appointment.getStatus()
                );
            } catch (Exception e) {
                System.err.println("Database updated, but failed to send email: " + e.getMessage());
                // We don't return an error to the frontend here, because the database update was still successful!
            }

            return ResponseEntity.ok("Status Updated");
        }
        return ResponseEntity.notFound().build();
    }


}