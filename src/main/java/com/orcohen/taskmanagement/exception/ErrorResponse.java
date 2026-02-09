package com.orcohen.taskmanagement.exception;

import java.time.Instant;
import java.util.Map;

public record ErrorResponse(
        String message,
        Instant timestamp,
        String path,
        Map<String, String> errors
) {
}
