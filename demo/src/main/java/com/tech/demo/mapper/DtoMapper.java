package com.tech.demo.mapper;

import com.tech.demo.dto.*;
import com.tech.demo.model.*;

import java.util.stream.Collectors;

public class DtoMapper {

    // ===== User =====
    public static UserResponse toUserResponse(User user) {
        if (user == null) return null;
        UserResponse dto = new UserResponse();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        return dto;
    }

    public static User toUserEntity(UserRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword()); // encode in AuthController
        return user;
    }

    // ===== Project =====
    public static ProjectResponse toProjectResponse(Project project) {
        ProjectResponse dto = new ProjectResponse();
        dto.setId(project.getId());
        dto.setName(project.getName());
        dto.setDescription(project.getDescription());
        if (project.getOwner() != null) {
            dto.setOwnerId(project.getOwner().getId());
        }

        if (project.getColumns() != null) {
            dto.setColumns(project.getColumns().stream()
                    .map(DtoMapper::toColumnResponse)
                    .collect(Collectors.toList()));
        }

        if (project.getMembers() != null) {
            dto.setMembers(project.getMembers().stream()
                    .map(DtoMapper::toUserResponse)
                    .collect(Collectors.toList()));
        }
        return dto;
    }

    public static Project toProjectEntity(ProjectRequest request, User owner) {
        Project project = new Project();
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setOwner(owner);
        return project;
    }

    // ===== Column =====
    public static ColumnResponse toColumnResponse(ColumnEntity column) {
        ColumnResponse dto = new ColumnResponse();
        dto.setId(column.getId());
        dto.setName(column.getName());
        dto.setPosition(column.getPosition());
        if (column.getProject() != null) {
            dto.setProjectId(column.getProject().getId());
        }
        return dto;
    }

    public static ColumnEntity toColumnEntity(ColumnRequest request, Project project) {
        ColumnEntity column = new ColumnEntity();
        column.setName(request.getName());
        column.setPosition(request.getPosition());
        column.setProject(project);
        return column;
    }

    // ===== Task =====
    public static TaskResponse toTaskResponse(Task task) {
        TaskResponse response = new TaskResponse();
        response.setId(task.getId());
        response.setTitle(task.getTitle());
        response.setDescription(task.getDescription());
        response.setPriority(task.getPriority());
        response.setDueDate(task.getDueDate());
        response.setPosition(task.getPosition());
        response.setStatus(task.getStatus());
        
        if (task.getColumn() != null) {
            response.setColumnId(task.getColumn().getId());
        }

        if (task.getAssignee() != null) {
            response.setAssignee(task.getAssignee().getUsername());
        }

        if (task.getComments() != null) {
            response.setComments(task.getComments().stream()
                    .map(DtoMapper::toCommentResponse)
                    .collect(Collectors.toList()));
        }

        if (task.getAttachments() != null) {
            response.setAttachments(task.getAttachments().stream()
                    .map(DtoMapper::toAttachmentResponse)
                    .collect(Collectors.toList()));
        }

        return response;
    }

    public static Task toTaskEntity(TaskRequest request, ColumnEntity column) {
        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setDueDate(request.getDueDate());
        task.setPosition(request.getPosition());
        task.setStatus(request.getStatus());
        task.setColumn(column);
        return task;
    }

    // ===== Comment & Attachment =====
    public static TaskCommentResponse toCommentResponse(TaskComment comment) {
        TaskCommentResponse dto = new TaskCommentResponse();
        dto.setId(comment.getId());
        dto.setContent(comment.getContent());
        dto.setCreatedAt(comment.getCreatedAt());
        if (comment.getAuthor() != null) {
            dto.setAuthorName(comment.getAuthor().getUsername());
        }
        if (comment.getMentions() != null) {
            dto.setMentions(comment.getMentions().stream()
                    .map(User::getUsername)
                    .collect(Collectors.toSet()));
        }
        return dto;
    }

    public static TaskAttachmentResponse toAttachmentResponse(TaskAttachment attachment) {
        TaskAttachmentResponse dto = new TaskAttachmentResponse();
        dto.setId(attachment.getId());
        dto.setFileName(attachment.getFileName());
        dto.setFilePath(attachment.getFilePath());
        dto.setContentType(attachment.getContentType());
        dto.setFileSize(attachment.getFileSize());
        dto.setUploadedAt(attachment.getCreatedAt());
        if (attachment.getUploadedBy() != null) {
            dto.setUploadedBy(attachment.getUploadedBy().getUsername());
        }
        return dto;
    }
}
