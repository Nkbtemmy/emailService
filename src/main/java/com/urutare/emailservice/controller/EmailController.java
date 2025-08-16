package com.urutare.emailservice.controller;

import com.urutare.emailservice.dto.EmailRequest;
import com.urutare.emailservice.dto.EmailResponse;
import com.urutare.emailservice.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/email-service")
public class EmailController {

    @Autowired
    private EmailService emailService;

    @PostMapping("/send")
    public EmailResponse sendEmail(@RequestBody EmailRequest request) {
        try {
            emailService.sendEmail(request);
            return new EmailResponse(true, "Email sent successfully", null);
        } catch (Exception e) {
            e.printStackTrace();
            return new EmailResponse(false, "Failed to send email", e.getMessage());
        }
    }

    @GetMapping("/hello")
    public List<String> helloWorld() {
        return List.of("Welcome to the Email Service",
                "This service is responsible for sending emails",
                "You can use it to send notifications, alerts, and other email communications");
    }
}
