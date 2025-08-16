package com.urutare.emailservice.service;

import com.urutare.emailservice.dto.EmailRequest;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendEmail(EmailRequest request) throws Exception {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

        // Wrap sender in "Name <email>" format
        helper.setFrom(new InternetAddress("noreply@urutare.com", request.getFromName()));

        helper.setTo(request.getTo().toArray(new String[0]));
        helper.setSubject(request.getSubject());
        helper.setText(request.getTemplate(), true); // true = HTML

        mailSender.send(mimeMessage);
    }
}

