package com.hospital.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "doctors")
@Data
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String specialization;
    private String department;
    private int experienceYears;
    private Long userId;

    @Column(name = "lunch_start")
    private String lunchStartTime = "13:00"; // Default 1:00 PM

    @Column(name = "lunch_end")
    private String lunchEndTime = "14:00";   // Default 2:00 PM

    // This creates a separate lightweight table automatically to store multiple holiday dates!
    @ElementCollection
    private Set<String> holidays = new HashSet<>();
}