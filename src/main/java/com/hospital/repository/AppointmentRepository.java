package com.hospital.repository;

import com.hospital.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByUserId(Long userId);
    List<Appointment> findByDoctorUserId(Long doctorUserId);
    // Finds all appointments for a doctor on a specific day
    List<Appointment> findByDoctorIdAndAppointmentDate(Long doctorId, String appointmentDate);
    boolean existsByDoctorIdAndAppointmentDateAndAppointmentTime(Long doctorId, String appointmentDate, String appointmentTime);
    boolean existsByUserIdAndDoctorIdAndStatusIn(Long userId, Long doctorId, List<String> activeStatuses);
}