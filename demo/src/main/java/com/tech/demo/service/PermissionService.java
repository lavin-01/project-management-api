package com.tech.demo.service;

import com.tech.demo.model.Task;
import com.tech.demo.repository.TaskRepository;
import com.tech.demo.repository.UserPermissionRepository;
import org.springframework.stereotype.Service;
import jakarta.persistence.EntityNotFoundException;

@Service
public class PermissionService {

    private final UserPermissionRepository userPermissionRepository;
    private final TaskRepository taskRepository;

    public PermissionService(UserPermissionRepository userPermissionRepository, 
                           TaskRepository taskRepository) {
        this.userPermissionRepository = userPermissionRepository;
        this.taskRepository = taskRepository;
    }

    public boolean hasPermission(Long userId, String permission, Long projectId) {
        return userPermissionRepository.existsByUserIdAndPermissionNameAndProjectId(
            userId, permission, projectId);
    }

    public boolean canEditTask(Long userId, Long taskId) {
        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new EntityNotFoundException("Task not found"));
        
        // Can edit if user is task creator, assignee, or has project edit permission
        return (task.getCreator() != null && task.getCreator().getId().equals(userId)) ||
               (task.getAssignee() != null && task.getAssignee().getId().equals(userId)) ||
               hasPermission(userId, "EDIT_TASK", task.getProject().getId());
    }

    public boolean canDeleteTask(Long userId, Long taskId) {
        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new EntityNotFoundException("Task not found"));
        
        // Can delete if user is task creator or has project delete permission
        return (task.getCreator() != null && task.getCreator().getId().equals(userId)) ||
               hasPermission(userId, "DELETE_TASK", task.getProject().getId());
    }

    public boolean canEditProject(Long userId, Long projectId) {
        return hasPermission(userId, "EDIT_PROJECT", projectId);
    }

    public boolean canDeleteProject(Long userId, Long projectId) {
        return hasPermission(userId, "DELETE_PROJECT", projectId);
    }

    public boolean canAddUsersToProject(Long userId, Long projectId) {
        return hasPermission(userId, "ADD_USERS", projectId);
    }
}
