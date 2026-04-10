package com.tech.demo.dto.analytics;

public class ProjectStatsDTO {
    private String status;
    private Long count;

    public ProjectStatsDTO() {}

    public ProjectStatsDTO(String status, Long count) {
        this.status = status;
        this.count = count;
    }

    // Getters and Setters
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }
}
