package com.hospital;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling; // IMPORT THIS

@SpringBootApplication
@EnableScheduling // <--- ADD THIS ANNOTATION HERE
public class HospitalBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(HospitalBackendApplication.class, args);
    }
}