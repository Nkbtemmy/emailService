package com.urutare.emailservice.dto;

import java.time.LocalDateTime;

public class EmailResponse {
    private boolean success;
    private String message;
    private String error;
    private LocalDateTime timestamp;

    public EmailResponse(boolean success, String message, String error) {
        this.success = success;
        this.message = message;
        this.error = error;
        this.timestamp = LocalDateTime.now();
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getError() {
        return error;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
