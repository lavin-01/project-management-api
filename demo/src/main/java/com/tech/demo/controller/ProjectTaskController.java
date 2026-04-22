package com.tech.demo.controller;

import com.tech.demo.dto.TaskResponse;
import com.tech.demo.mapper.DtoMapper;
import com.tech.demo.model.Task;
import com.tech.demo.repository.TaskRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/projects")
public class ProjectTaskController {

    private final TaskRepository taskRepository;

    public ProjectTaskController(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @GetMapping("/{projectId}/tasks")
    public ResponseEntity<List<TaskResponse>> getTasksByProject(@PathVariable Long projectId) {
        // Now using the direct project_id column in the tasks table
        List<Task> tasks = taskRepository.findByProjectId(projectId);
        List<TaskResponse> response = tasks.stream()
            .map(DtoMapper::toTaskResponse)
            .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }
}
