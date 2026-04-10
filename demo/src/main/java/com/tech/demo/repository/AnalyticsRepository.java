package com.tech.demo.repository;

import com.tech.demo.dto.analytics.ProjectStatsDTO;
import com.tech.demo.dto.analytics.TaskTrendDTO;
import com.tech.demo.dto.analytics.UserPerformanceDTO;
import com.tech.demo.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface AnalyticsRepository extends JpaRepository<Task, Long> {
    
    // We extend JpaRepository<Task, Long> just to get the infrastructure, but we focus on custom queries.

    @Query("SELECT new com.tech.demo.dto.analytics.TaskTrendDTO(CAST(t.createdAt AS date), COUNT(t)) " +
           "FROM Task t WHERE t.createdAt >= :startDate GROUP BY CAST(t.createdAt AS date)")
    List<TaskTrendDTO> getTaskTrends(@Param("startDate") java.time.LocalDateTime startDate);
    
    @Query("SELECT new com.tech.demo.dto.analytics.UserPerformanceDTO(u.username, " +
           "COUNT(t), SUM(CASE WHEN t.status = 'COMPLETED' THEN 1 ELSE 0 END)) " +
           "FROM User u LEFT JOIN u.assignedTasks t GROUP BY u.id, u.username")
    List<UserPerformanceDTO> getUserPerformance();
    
    @Query("SELECT COUNT(t) FROM Task t WHERE t.dueDate < CURRENT_DATE AND t.status != 'COMPLETED'")
    Long getOverdueTaskCount();
}
