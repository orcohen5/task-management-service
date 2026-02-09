package com.orcohen.taskmanagement.dto;

import com.orcohen.taskmanagement.model.Priority;
import com.orcohen.taskmanagement.model.Status;
import java.time.Instant;

public record TaskResponse(
        Long id,
        String title,
        String description,
        Priority priority,
        Status status,
        Instant createdAt,
        Instant completedAt
) {
}
