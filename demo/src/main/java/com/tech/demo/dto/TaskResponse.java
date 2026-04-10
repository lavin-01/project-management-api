package com.tech.demo.dto;

import java.time.LocalDate;
import java.util.List;

public class TaskResponse {
    private Long id;
    private String title;
    private String description;
    private Integer priority;
    private LocalDate dueDate;
    private Integer position;
    private String status;
    private String assignee;
    private Long columnId;
    private List<TaskCommentResponse> comments;
    private List<TaskAttachmentResponse> attachments;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Integer getPosition() {
        return position;
    }

    public void setPosition(Integer position) {
        this.position = position;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAssignee() {
        return assignee;
    }

    public void setAssignee(String assignee) {
        this.assignee = assignee;
    }

    public Long getColumnId() {
        return columnId;
    }

    public void setColumnId(Long columnId) {
        this.columnId = columnId;
    }

    public List<TaskCommentResponse> getComments() {
        return comments;
    }

    public void setComments(List<TaskCommentResponse> comments) {
        this.comments = comments;
    }

    public List<TaskAttachmentResponse> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<TaskAttachmentResponse> attachments) {
        this.attachments = attachments;
    }
}
