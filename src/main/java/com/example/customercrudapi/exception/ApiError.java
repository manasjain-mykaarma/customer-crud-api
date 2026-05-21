package com.example.customercrudapi.exception;

import java.time.LocalDateTime;
import java.util.Map;

public record ApiError(
        int status,
        String message,
        LocalDateTime timestamp,
        Map<String, String> errors
) {
    static ApiError of(int status, String message) {
        return new ApiError(status, message, LocalDateTime.now(), Map.of());
    }

    static ApiError withErrors(int status, String message, Map<String, String> errors) {
        return new ApiError(status, message, LocalDateTime.now(), errors);
    }
}
