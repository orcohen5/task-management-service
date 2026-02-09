package com.orcohen.taskmanagement.dto;

import com.orcohen.taskmanagement.model.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTaskRequest(
        @NotBlank(message = "title is required")
        @Size(max = 255, message = "title must be at most 255 characters")
        String title,
        @Size(max = 2000, message = "description must be at most 2000 characters")
        String description,
        Priority priority
) {
}
