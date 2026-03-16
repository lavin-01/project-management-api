package com.tech.demo.service;

import com.tech.demo.dto.TaskRequest;
import com.tech.demo.dto.TaskResponse;
import com.tech.demo.mapper.DtoMapper;
import com.tech.demo.model.Task;
import com.tech.demo.model.ColumnEntity;
import com.tech.demo.model.User;
import com.tech.demo.repository.TaskRepository;
import com.tech.demo.repository.ColumnRepository;
import com.tech.demo.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final ColumnRepository columnRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, ColumnRepository columnRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.columnRepository = columnRepository;
        this.userRepository = userRepository;
    }

    public TaskResponse createTask(TaskRequest request, String username) {
        ColumnEntity column = columnRepository.findById(request.getColumnId())
                .orElseThrow(() -> new RuntimeException("Column not found"));
        if (!column.getProject().getOwner().getUsername().equals(username)) {
            throw new AccessDeniedException("Not your project");
        }
        Task task = DtoMapper.toTaskEntity(request, column);
        return DtoMapper.toTaskResponse(taskRepository.save(task));
    }

    public Page<TaskResponse> searchTasks(String username, String status, Integer priority,
                                          LocalDate startDate, LocalDate endDate, String keyword,
                                          Pageable pageable) {
        Page<Task> tasks;
        if (status != null) {
            tasks = taskRepository.findByStatusAndColumnProjectOwnerUsername(status, username, pageable);
        } else if (priority != null) {
            tasks = taskRepository.findByPriorityAndColumnProjectOwnerUsername(priority, username, pageable);
        } else if (startDate != null && endDate != null) {
            tasks = taskRepository.findByDueDateBetweenAndColumnProjectOwnerUsername(startDate, endDate, username, pageable);
        } else if (keyword != null && !keyword.isEmpty()) {
            tasks = taskRepository.findByTitleContainingIgnoreCaseAndColumnProjectOwnerUsername(keyword, username, pageable);
        } else {
            tasks = taskRepository.findByColumnProjectOwnerUsername(username, pageable);
        }
        return tasks.map(DtoMapper::toTaskResponse);
    }

    public TaskResponse getTaskById(Long id, String username) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        if (!task.getColumn().getProject().getOwner().getUsername().equals(username)) {
            throw new AccessDeniedException("Not your task");
        }
        return DtoMapper.toTaskResponse(task);
    }

    public List<TaskResponse> getAllTasks(String username) {
        return taskRepository.findByColumnProjectOwnerUsername(username, Pageable.unpaged())
                .map(DtoMapper::toTaskResponse).getContent();
    }

    public TaskResponse updateTask(Long id, TaskRequest request, String username) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        if (!task.getColumn().getProject().getOwner().getUsername().equals(username)) {
            throw new AccessDeniedException("Not your task");
        }
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        return DtoMapper.toTaskResponse(taskRepository.save(task));
    }
    public TaskResponse patchTask(Long id, Map<String, Object> updates, String username) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (!task.getColumn().getProject().getOwner().getUsername().equals(username)) {
            throw new AccessDeniedException("Not your task");
        }

        if (updates.containsKey("title")) {
            task.setTitle((String) updates.get("title"));
        }
        if (updates.containsKey("status")) {
            task.setStatus((String) updates.get("status"));
        }
        if (updates.containsKey("priority")) {
            task.setPriority((Integer) updates.get("priority"));
        }
        if (updates.containsKey("assignee")) {
            String assigneeUsername = (String) updates.get("assignee");
            User assigneeUser = userRepository.findByUsername(assigneeUsername)
                    .orElseThrow(() -> new RuntimeException("Assignee user not found"));
            task.setAssignee(assigneeUser); // <-- now correct type
        }

        return DtoMapper.toTaskResponse(taskRepository.save(task));
    }



    public void deleteTask(Long id, String username) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        if (!task.getColumn().getProject().getOwner().getUsername().equals(username)) {
            throw new AccessDeniedException("Not your task");
        }
        taskRepository.delete(task);
    }
}
