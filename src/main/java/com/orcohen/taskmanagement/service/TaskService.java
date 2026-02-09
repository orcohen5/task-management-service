package com.orcohen.taskmanagement.service;

import com.orcohen.taskmanagement.dto.CreateTaskRequest;
import com.orcohen.taskmanagement.dto.TaskResponse;
import com.orcohen.taskmanagement.dto.UpdateTaskRequest;
import com.orcohen.taskmanagement.exception.BadRequestException;
import com.orcohen.taskmanagement.exception.DuplicateTaskTitleException;
import com.orcohen.taskmanagement.exception.ResourceNotFoundException;
import com.orcohen.taskmanagement.model.Priority;
import com.orcohen.taskmanagement.model.Status;
import com.orcohen.taskmanagement.model.Task;
import com.orcohen.taskmanagement.repository.TaskRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final Clock clock;

    public TaskService(TaskRepository taskRepository, Clock clock) {
        this.taskRepository = taskRepository;
        this.clock = clock;
    }

    @Transactional
    public TaskResponse createTask(CreateTaskRequest request) {
        LocalDate today = LocalDate.now(clock);
        DayRange dayRange = dayRangeFor(today);
        String normalizedTitle = normalizeTitle(request.title());

        if (taskRepository.existsByTitleAndCreatedAtBetween(
                normalizedTitle,
                dayRange.startInclusive(),
                dayRange.endInclusive()
        )) {
            throw new DuplicateTaskTitleException(normalizedTitle, today);
        }

        Task task = new Task(normalizedTitle);
        task.setDescription(request.description());

        if (request.priority() != null) {
            task.setPriority(request.priority());
        }

        task.setCreatedAt(Instant.now(clock));
        Task saved = taskRepository.save(task);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public TaskResponse getTask(long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + id));

        return toResponse(task);
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> listTasks() {
        return taskRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> listUrgentTasks() {
        return taskRepository.findByStatus(Status.PENDING).stream()
                .sorted(Comparator
                        .comparingInt((Task task) -> priorityRank(task.getPriority()))
                        .thenComparing(Task::getCreatedAt))
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public TaskResponse updateTask(long id, UpdateTaskRequest request) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + id));

        applyTitleUpdate(task, request);
        applyDetailsUpdate(task, request);
        applyStatusUpdate(task, request);

        return toResponse(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(long id) {
        if (!taskRepository.existsById(id)) {
            throw new ResourceNotFoundException("Task not found: " + id);
        }

        taskRepository.deleteById(id);
    }

    private TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getPriority(),
                task.getStatus(),
                task.getCreatedAt(),
                task.getCompletedAt()
        );
    }

    private int priorityRank(Priority priority) {
        if (priority == Priority.HIGH) {
            return 0;
        }
        if (priority == Priority.MEDIUM) {
            return 1;
        }
        return 2;
    }

    private void applyTitleUpdate(Task task, UpdateTaskRequest request) {
        if (request.title() == null) {
            return;
        }
        if (request.title().isBlank()) {
            throw new BadRequestException("title must not be blank");
        }
        String normalizedTitle = normalizeTitle(request.title());
        if (normalizedTitle.equals(task.getTitle())) {
            return;
        }

        ZoneId zoneId = clock.getZone();
        LocalDate createdDate = LocalDate.ofInstant(task.getCreatedAt(), zoneId);
        DayRange dayRange = dayRangeFor(createdDate);

        if (taskRepository.existsByTitleAndCreatedAtBetweenAndIdNot(
                normalizedTitle,
                dayRange.startInclusive(),
                dayRange.endInclusive(),
                task.getId()
        )) {
            throw new DuplicateTaskTitleException(normalizedTitle, createdDate);
        }

        task.setTitle(normalizedTitle);
    }

    private void applyDetailsUpdate(Task task, UpdateTaskRequest request) {
        if (request.description() != null) {
            task.setDescription(request.description());
        }
        if (request.priority() != null) {
            task.setPriority(request.priority());
        }
    }

    private void applyStatusUpdate(Task task, UpdateTaskRequest request) {
        if (request.status() == null) {
            return;
        }
        
        task.setStatus(request.status());

        if (request.status() == Status.DONE) {
            if (task.getCompletedAt() == null) {
                task.setCompletedAt(Instant.now(clock));
            }
        } else {
            task.setCompletedAt(null);
        }
    }

    private String normalizeTitle(String title) {
        return title.trim();
    }

    private DayRange dayRangeFor(LocalDate date) {
        ZoneId zoneId = clock.getZone();
        Instant startOfDay = date.atStartOfDay(zoneId).toInstant();
        Instant endOfDayInclusive = date.plusDays(1).atStartOfDay(zoneId).toInstant().minusNanos(1);

        return new DayRange(startOfDay, endOfDayInclusive);
    }

    private record DayRange(Instant startInclusive, Instant endInclusive) {
    }
}
