package com.telco.backend.dto.error;

import java.time.LocalDateTime;

public class ApiErrorResponse {

    private LocalDateTime timestamp;
    private String path;
    private String error;
    private String message;

    public ApiErrorResponse(
            LocalDateTime timestamp,
            String path,
            String error,
            String message
    ) {
        this.timestamp = timestamp;
        this.path = path;
        this.error = error;
        this.message = message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getPath() {
        return path;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }
}