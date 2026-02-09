package com.orcohen.taskmanagement.controller;

import com.orcohen.taskmanagement.dto.CreateTaskRequest;
import com.orcohen.taskmanagement.dto.TaskResponse;
import com.orcohen.taskmanagement.dto.UpdateTaskRequest;
import com.orcohen.taskmanagement.service.TaskService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse create(@Valid @RequestBody CreateTaskRequest request) {
        return taskService.createTask(request);
    }

    @GetMapping("/{id}")
    public TaskResponse getById(@PathVariable long id) {
        return taskService.getTask(id);
    }

    @GetMapping
    public List<TaskResponse> list() {
        return taskService.listTasks();
    }

    @GetMapping("/urgent")
    public List<TaskResponse> urgent() {
        return taskService.listUrgentTasks();
    }

    @PutMapping("/{id}")
    public TaskResponse update(
            @PathVariable long id,
            @Valid @RequestBody UpdateTaskRequest request
    ) {
        return taskService.updateTask(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        taskService.deleteTask(id);
    }
}
