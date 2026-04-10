package com.tech.demo.dto.analytics;

public class UserPerformanceDTO {
    private String username;
    private Long totalTasks;
    private Long completedTasks;

    public UserPerformanceDTO() {}

    public UserPerformanceDTO(String username, Long totalTasks, Long completedTasks) {
        this.username = username;
        this.totalTasks = totalTasks;
        this.completedTasks = completedTasks;
    }

    // Getters and Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Long getTotalTasks() {
        return totalTasks;
    }

    public void setTotalTasks(Long totalTasks) {
        this.totalTasks = totalTasks;
    }

    public Long getCompletedTasks() {
        return completedTasks;
    }

    public void setCompletedTasks(Long completedTasks) {
        this.completedTasks = completedTasks;
    }
}
