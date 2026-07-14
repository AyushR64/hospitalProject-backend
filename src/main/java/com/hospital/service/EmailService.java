package com.hospital.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendAppointmentStatusEmail(String toEmail, String patientName, String doctorName, String date, String time, String status) {
        SimpleMailMessage message = new SimpleMailMessage();

        // This must match the email in your application.properties
        message.setFrom("your-hospital-email@gmail.com");
        message.setTo(toEmail);

        String subject = "HealthCare+ Appointment Update: " + status;
        String body = "Dear " + patientName + ",\n\n"
                + "There is an update regarding your appointment with Dr. " + doctorName + ".\n\n"
                + "Date: " + date + "\n"
                + "Time: " + time + "\n"
                + "Status: " + status + "\n\n";

        if ("CONFIRMED".equalsIgnoreCase(status)) {
            body += "Your appointment is confirmed. Please arrive 10 minutes early.\n";
        } else if ("CANCELLED".equalsIgnoreCase(status)) {
            body += "Unfortunately, this appointment has been cancelled by the doctor. Please log in to reschedule.\n";
        }

        body += "\nThank you,\nHealthCare+ Team";

        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
        System.out.println("Email successfully sent to: " + toEmail);
    }
}