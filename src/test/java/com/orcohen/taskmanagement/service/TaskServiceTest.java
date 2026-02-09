package com.orcohen.taskmanagement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.orcohen.taskmanagement.dto.CreateTaskRequest;
import com.orcohen.taskmanagement.dto.TaskResponse;
import com.orcohen.taskmanagement.dto.UpdateTaskRequest;
import com.orcohen.taskmanagement.exception.DuplicateTaskTitleException;
import com.orcohen.taskmanagement.model.Priority;
import com.orcohen.taskmanagement.model.Status;
import com.orcohen.taskmanagement.model.Task;
import com.orcohen.taskmanagement.repository.TaskRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.context.TestConfiguration;

@DataJpaTest
@Import({TaskService.class, TaskServiceTest.TestClockConfig.class})
class TaskServiceTest {

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskRepository taskRepository;

    @Test
    void createTask_rejectsDuplicateTitleOnSameDay() {
        CreateTaskRequest request = new CreateTaskRequest("Duplicate", null, Priority.MEDIUM);
        taskService.createTask(request);

        DuplicateTaskTitleException ex = assertThrows(
                DuplicateTaskTitleException.class,
                () -> taskService.createTask(request)
        );
        assertEquals("Task title already exists for 2026-02-09: Duplicate", ex.getMessage());
    }

    @Test
    void listUrgentTasks_sortsByPriorityAndCreatedAt() {
        Task highLate = buildTask("high-late", Priority.HIGH, Instant.parse("2026-02-09T10:00:00Z"));
        Task highEarly = buildTask("high-early", Priority.HIGH, Instant.parse("2026-02-09T09:00:00Z"));
        Task medium = buildTask("medium", Priority.MEDIUM, Instant.parse("2026-02-09T08:00:00Z"));
        Task low = buildTask("low", Priority.LOW, Instant.parse("2026-02-09T07:00:00Z"));
        Task done = buildTask("done", Priority.HIGH, Instant.parse("2026-02-09T06:00:00Z"));
        done.setStatus(Status.DONE);
        done.setCompletedAt(Instant.parse("2026-02-09T06:30:00Z"));

        taskRepository.saveAll(List.of(highLate, highEarly, medium, low, done));

        List<TaskResponse> urgent = taskService.listUrgentTasks();
        List<String> titles = urgent.stream().map(TaskResponse::title).toList();

        assertEquals(List.of("high-early", "high-late", "medium", "low"), titles);
    }

    @Test
    void updateTask_rejectsDuplicateTitleOnSameDay() {
        Task first = buildTask("first", Priority.MEDIUM, Instant.parse("2026-02-09T09:00:00Z"));
        Task second = buildTask("second", Priority.MEDIUM, Instant.parse("2026-02-09T10:00:00Z"));
        taskRepository.saveAll(List.of(first, second));

        UpdateTaskRequest request = new UpdateTaskRequest("second", null, null, null);
        DuplicateTaskTitleException ex = assertThrows(
                DuplicateTaskTitleException.class,
                () -> taskService.updateTask(first.getId(), request)
        );

        assertEquals("Task title already exists for 2026-02-09: second", ex.getMessage());
    }

    private Task buildTask(String title, Priority priority, Instant createdAt) {
        Task task = new Task(title);
        task.setPriority(priority);
        task.setStatus(Status.PENDING);
        task.setCreatedAt(createdAt);

        return task;
    }

    @TestConfiguration
    static class TestClockConfig {
        @Bean
        Clock clock() {
            return Clock.fixed(Instant.parse("2026-02-09T12:00:00Z"), ZoneId.of("UTC"));
        }
    }
}
