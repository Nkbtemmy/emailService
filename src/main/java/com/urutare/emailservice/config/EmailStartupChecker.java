package com.urutare.emailservice.config;

import jakarta.mail.AuthenticationFailedException;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.util.Properties;
import java.util.concurrent.CompletableFuture;

@Component
public class EmailStartupChecker implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(EmailStartupChecker.class);
    private static final int CONNECTION_TIMEOUT = 10000; // 10 seconds
    private static final int READ_TIMEOUT = 10000; // 10 seconds

    @Value("${spring.mail.host:}")
    private String mailHost;

    @Value("${spring.mail.port:587}")
    private int mailPort;

    @Value("${spring.mail.username:}")
    private String username;

    @Value("${spring.mail.password:}")
    private String password;

    @Value("${spring.mail.properties.mail.smtp.auth:true}")
    private boolean smtpAuth;

    @Value("${spring.mail.properties.mail.smtp.starttls.enable:true}")
    private boolean starttls;

    @Value("${spring.mail.properties.mail.smtp.ssl.enable:false}")
    private boolean sslEnable;

    @Value("${email.validation.enabled:true}")
    private boolean validationEnabled;

    @Value("${email.validation.fail-fast:false}")
    private boolean failFast;

    private final JavaMailSender javaMailSender;

    public EmailStartupChecker(JavaMailSender javaMailSender) {
        this.javaMailSender = javaMailSender;
    }

    @Override
    public void run(String... args) {
        if (!validationEnabled) {
            logger.info("📧 Email validation is disabled. Skipping connection check.");
            return;
        }

        logger.info("🔍 Starting email server connectivity validation...");

        if (!validateConfiguration()) {
            return;
        }

        if (failFast) {
            // Synchronous validation for fail-fast behavior
            validateConnection();
        } else {
            // Asynchronous validation to not block startup
            CompletableFuture.runAsync(this::validateConnection)
                    .exceptionally(throwable -> {
                        logger.error("❌ Async email validation failed", throwable);
                        return null;
                    });
        }
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        if (validationEnabled && !failFast) {
            logger.info("📧 Application ready - performing final email connectivity check");
            validateConnection();
        }
    }

    private boolean validateConfiguration() {
        boolean isValid = true;

        if (mailHost == null || mailHost.trim().isEmpty()) {
            logger.error("❌ Email host is not configured (spring.mail.host)");
            isValid = false;
        }

        if (username == null || username.trim().isEmpty()) {
            logger.warn("⚠️ Email username is not configured (spring.mail.username)");
        }

        if (password == null || password.trim().isEmpty()) {
            logger.warn("⚠️ Email password is not configured (spring.mail.password)");
        }

        if (mailPort <= 0 || mailPort > 65535) {
            logger.error("❌ Invalid email port: {} (spring.mail.port)", mailPort);
            isValid = false;
        }

        if (!isValid) {
            String message = "Email configuration is invalid. Please check your application properties.";
            logger.error("❌ {}", message);
            if (failFast) {
                throw new IllegalStateException(message);
            }
        }

        return isValid;
    }

    private void validateConnection() {
        Properties props = createMailProperties();

        logger.info("📧 Testing connection to {}:{} with username: {}",
                maskHost(mailHost), mailPort, maskUsername(username));

        Session session = Session.getInstance(props);
        session.setDebug(logger.isDebugEnabled());

        try (Transport transport = session.getTransport("smtp")) {
            // Set timeouts
            transport.connect(mailHost, mailPort, username, password);

            logger.info("✅ Email server connection successful!");
            logger.info("📊 Connection Details:");
            logger.info("   • Host: {}", maskHost(mailHost));
            logger.info("   • Port: {}", mailPort);
            logger.info("   • Username: {}", maskUsername(username));
            logger.info("   • Authentication: {}", smtpAuth ? "Enabled" : "Disabled");
            logger.info("   • STARTTLS: {}", starttls ? "Enabled" : "Disabled");
            logger.info("   • SSL: {}", sslEnable ? "Enabled" : "Disabled");

        } catch (AuthenticationFailedException e) {
            String message = "Authentication failed. Please verify your email credentials.";
            logger.error("🔐 {}", message, e);
            handleConnectionFailure(message, e);

        } catch (MessagingException e) {
            String message = String.format("Failed to connect to email server %s:%d - %s",
                    mailHost, mailPort, e.getMessage());
            logger.error("❌ {}", message, e);
            handleConnectionFailure(message, e);

        } catch (Exception e) {
            String message = "Unexpected error during email server validation";
            logger.error("💥 {}", message, e);
            handleConnectionFailure(message, e);
        }
    }

    private Properties createMailProperties() {
        Properties props = new Properties();
        props.put("mail.smtp.auth", smtpAuth);
        props.put("mail.smtp.starttls.enable", starttls);
        props.put("mail.smtp.ssl.enable", sslEnable);
        props.put("mail.smtp.host", mailHost);
        props.put("mail.smtp.port", mailPort);
        props.put("mail.smtp.connectiontimeout", CONNECTION_TIMEOUT);
        props.put("mail.smtp.timeout", READ_TIMEOUT);
        props.put("mail.smtp.writetimeout", READ_TIMEOUT);

        // Additional security properties
        if (starttls) {
            props.put("mail.smtp.starttls.required", "true");
        }

        if (sslEnable) {
            props.put("mail.smtp.ssl.protocols", "TLSv1.2 TLSv1.3");
        }

        return props;
    }

    private void handleConnectionFailure(String message, Exception e) {
        if (failFast) {
            throw new IllegalStateException(message, e);
        } else {
            logger.warn("⚠️ Application will continue running despite email connectivity issues.");
            logger.info("💡 Troubleshooting tips:");
            logger.info("   • Verify your email server settings in application.properties");
            logger.info("   • Check if your email provider requires app-specific passwords");
            logger.info("   • Ensure firewall/network allows outbound connections on port {}", mailPort);
            logger.info("   • For Gmail: Enable 2FA and use App Passwords");
            logger.info("   • For corporate emails: Check with your IT department");
        }
    }

    private String maskHost(String host) {
        if (host == null || host.length() <= 4) {
            return host;
        }
        return host.substring(0, 2) + "***" + host.substring(host.length() - 2);
    }

    private String maskUsername(String username) {
        if (username == null || username.length() <= 4) {
            return "***";
        }
        int atIndex = username.indexOf('@');
        if (atIndex > 0) {
            String localPart = username.substring(0, atIndex);
            String domain = username.substring(atIndex);
            if (localPart.length() <= 2) {
                return "***" + domain;
            }
            return localPart.substring(0, 2) + "***" + domain;
        } else {
            return username.substring(0, 2) + "***";
        }
    }

    // Health check method for actuator or manual testing
    public boolean isEmailServerReachable() {
        if (!validationEnabled) {
            return true; // Assume OK if validation is disabled
        }

        try {
            validateConnection();
            return true;
        } catch (Exception e) {
            logger.debug("Email server health check failed", e);
            return false;
        }
    }
}