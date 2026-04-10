package com.tech.demo.event;

public class TaskCreatedEvent {
    private Long taskId;
    private String taskTitle;
    private Long projectId;
    private String assigneeId; // Using username/ID as string for WebSocket destination

    public TaskCreatedEvent(Long taskId, String taskTitle, Long projectId, String assigneeId) {
        this.taskId = taskId;
        this.taskTitle = taskTitle;
        this.projectId = projectId;
        this.assigneeId = assigneeId;
    }

    // Getters and Setters
    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public String getTaskTitle() {
        return taskTitle;
    }

    public void setTaskTitle(String taskTitle) {
        this.taskTitle = taskTitle;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getAssigneeId() {
        return assigneeId;
    }

    public void setAssigneeId(String assigneeId) {
        this.assigneeId = assigneeId;
    }
}
