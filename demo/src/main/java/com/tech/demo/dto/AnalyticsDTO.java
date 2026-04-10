package com.tech.demo.dto;

import com.tech.demo.dto.analytics.ProjectStatsDTO;
import com.tech.demo.dto.analytics.TaskTrendDTO;
import com.tech.demo.dto.analytics.UserPerformanceDTO;

import java.util.List;

public class AnalyticsDTO {
    private List<ProjectStatsDTO> projectStats;
    private List<TaskTrendDTO> taskTrends;
    private List<UserPerformanceDTO> userPerformance;
    private Long overdueTaskCount;

    // Getters and Setters
    public List<ProjectStatsDTO> getProjectStats() {
        return projectStats;
    }

    public void setProjectStats(List<ProjectStatsDTO> projectStats) {
        this.projectStats = projectStats;
    }

    public List<TaskTrendDTO> getTaskTrends() {
        return taskTrends;
    }

    public void setTaskTrends(List<TaskTrendDTO> taskTrends) {
        this.taskTrends = taskTrends;
    }

    public List<UserPerformanceDTO> getUserPerformance() {
        return userPerformance;
    }

    public void setUserPerformance(List<UserPerformanceDTO> userPerformance) {
        this.userPerformance = userPerformance;
    }

    public Long getOverdueTaskCount() {
        return overdueTaskCount;
    }

    public void setOverdueTaskCount(Long overdueTaskCount) {
        this.overdueTaskCount = overdueTaskCount;
    }
}
