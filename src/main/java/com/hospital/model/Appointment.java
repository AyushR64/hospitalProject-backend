package com.hospital.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "appointments", uniqueConstraints = {
        // FIX: Using the exact MySQL column names!
        @UniqueConstraint(columnNames = {"doctor_id", "app_date", "app_time"})
})
@Data
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 2. OPTIMISTIC LOCKING (Prevents Concurrent Updates)
    @Version
    private Long version;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    // Tells Jackson exactly how to convert the React string to LocalDate
    @Column(name = "app_date")
    private String appointmentDate;

    @Column(name = "app_time")
    private String appointmentTime;


    // Inside Appointment.java
    private String status = "PENDING"; // Defaults every new row to PENDING
    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public String getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(String appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public String getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(String appointmentTime) {
        this.appointmentTime = appointmentTime;
    }
}