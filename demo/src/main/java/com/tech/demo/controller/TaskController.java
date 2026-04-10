package com.tech.demo.controller;

import com.tech.demo.dto.TaskRequest;
import com.tech.demo.dto.TaskResponse;
import com.tech.demo.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public TaskResponse createTask(@Valid @RequestBody TaskRequest request, Authentication authentication) {
        String username = authentication.getName();
        return taskService.createTask(request, username);
    }

    @GetMapping("/search")
    public Page<TaskResponse> searchTasks(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer priority,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String keyword,
            Authentication authentication,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        String username = authentication.getName();
        return taskService.searchTasks(username, status, priority, startDate, endDate, keyword, pageable);
    }

    @GetMapping
    public List<TaskResponse> getAllTasks(Authentication authentication) {
        String username = authentication.getName();
        return taskService.getAllTasks(username);
    }

    @GetMapping("/{id}")
    public TaskResponse getTaskById(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        return taskService.getTaskById(id, username);
    }

    @PutMapping("/{id}")
    public TaskResponse updateTask(@PathVariable Long id, @Valid @RequestBody TaskRequest request, Authentication authentication) {
        String username = authentication.getName();
        return taskService.updateTask(id, request, username);
    }
    // PATCH endpoint for partial updates
    @PatchMapping("/{id}")
    public TaskResponse patchTask(@PathVariable Long id, @RequestBody Map<String, Object> updates, Principal principal) {
        String username = principal.getName();
        return taskService.patchTask(id, updates, username);
    }

    @DeleteMapping("/{id}")
    public void deleteTask(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        taskService.deleteTask(id, username);
    }
}
