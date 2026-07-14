package com.hospital.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import com.hospital.model.Doctor;
import com.hospital.repository.DoctorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/doctors")
@CrossOrigin(origins = "http://localhost:5173")
public class DoctorController {

    @Autowired
    private DoctorRepository doctorRepository;

    @GetMapping
    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    // --- NEW: Get Profile by User ID ---
    @GetMapping("/{userId}")
    public ResponseEntity<?> getDoctorProfile(@PathVariable Long userId) {
        Doctor doctor = doctorRepository.findByUserId(userId);
        if (doctor != null) {
            return ResponseEntity.ok(doctor);
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{userId}/schedule")
    public ResponseEntity<?> updateSchedule(@PathVariable Long userId, @RequestBody Map<String, Object> scheduleData) {
        Doctor doctor = doctorRepository.findByUserId(userId);

        if (doctor != null) {
            doctor.setLunchStartTime((String) scheduleData.get("lunchStartTime"));
            doctor.setLunchEndTime((String) scheduleData.get("lunchEndTime"));

            // Fix for the List to Set assignment error
            List<String> holidaysList = (List<String>) scheduleData.get("holidays");
            if (holidaysList != null) {
                doctor.setHolidays(new java.util.HashSet<>(holidaysList));
            } else {
                doctor.setHolidays(null);
            }

            doctorRepository.save(doctor);
            return ResponseEntity.ok("Schedule updated successfully");
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{userId}/profile")
    public ResponseEntity<?> updateProfile(@PathVariable Long userId, @RequestBody Doctor profileData) {
        // 1. Try to find the existing doctor profile
        Doctor doctor = doctorRepository.findByUserId(userId);

        // 2. THE FIX: If it DOES NOT exist yet, create a brand new one!
        if (doctor == null) {
            doctor = new Doctor();
            // Link this new doctor profile to the user account
            // Note: Make sure 'setUserId' matches your actual Doctor.java model!
            doctor.setUserId(userId);
        }

        // 3. Now update the fields (works for both old and brand new profiles)
        doctor.setName(profileData.getName());
        doctor.setSpecialization(profileData.getSpecialization());
        doctor.setDepartment(profileData.getDepartment());
        doctor.setExperienceYears(profileData.getExperienceYears());

        doctorRepository.save(doctor);
        return ResponseEntity.ok("Profile saved successfully");
    }
    @GetMapping("/search")
    public ResponseEntity<Page<Doctor>> searchDoctors(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String department,
            @RequestParam(defaultValue = "0") int page, // Default to first page (Index 0)
            @RequestParam(defaultValue = "9") int size) { // 9 is a great grid size for 3 columns!

        String searchName = (name != null && !name.trim().isEmpty()) ? name : null;
        String searchDept = (department != null && !department.trim().isEmpty()) ? department : null;

        // Bundle the pagination and sort logic together
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());

        return ResponseEntity.ok(doctorRepository.searchDoctors(searchName, searchDept, pageable));
    }


    @PostMapping("/save")
    public ResponseEntity<?> saveOrUpdateProfile(@RequestBody Doctor doctorRequest) {
        Doctor existingDoctor = doctorRepository.findByUserId(doctorRequest.getUserId());

        if (existingDoctor != null) {
            // YOU MUST HAVE THESE 3 LINES TO ACTUALLY UPDATE THE DATA!
            existingDoctor.setSpecialization(doctorRequest.getSpecialization());
            existingDoctor.setDepartment(doctorRequest.getDepartment());
            existingDoctor.setExperienceYears(doctorRequest.getExperienceYears());

            return ResponseEntity.ok(doctorRepository.save(existingDoctor));
        } else {
            return ResponseEntity.ok(doctorRepository.save(doctorRequest));
        }
    }

    // --- NEW: DELETE PROFILE ---
    @DeleteMapping("/delete/{userId}")
    public ResponseEntity<?> deleteDoctorProfile(@PathVariable Long userId) {
        Doctor doctor = doctorRepository.findByUserId(userId);
        if (doctor != null) {
            doctorRepository.delete(doctor);
            // Return a JSON response so Axios doesn't crash parsing it
            return ResponseEntity.ok().body("{\"message\": \"Profile successfully deleted\"}");
        }
        return ResponseEntity.notFound().build();
    }

}