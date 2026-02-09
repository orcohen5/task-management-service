package com.orcohen.taskmanagement.exception;

import java.time.LocalDate;

public class DuplicateTaskTitleException extends RuntimeException {
    public DuplicateTaskTitleException(String title, LocalDate date) {
        super("Task title already exists for " + date + ": " + title);
    }
}
