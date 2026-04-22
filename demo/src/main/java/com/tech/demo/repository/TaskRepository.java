package com.tech.demo.repository;

import com.tech.demo.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    @Query("SELECT t FROM Task t WHERE t.column.project.owner.username = :username OR EXISTS (SELECT 1 FROM t.column.project.members m WHERE m.username = :username)")
    Page<Task> findByColumnProjectOwnerUsername(String username, Pageable pageable);

    @Query("SELECT t FROM Task t WHERE t.status = :status AND (t.column.project.owner.username = :username OR EXISTS (SELECT 1 FROM t.column.project.members m WHERE m.username = :username))")
    Page<Task> findByStatusAndColumnProjectOwnerUsername(String status, String username, Pageable pageable);

    @Query("SELECT t FROM Task t WHERE t.priority = :priority AND (t.column.project.owner.username = :username OR EXISTS (SELECT 1 FROM t.column.project.members m WHERE m.username = :username))")
    Page<Task> findByPriorityAndColumnProjectOwnerUsername(Integer priority, String username, Pageable pageable);

    @Query("SELECT t FROM Task t WHERE t.dueDate BETWEEN :start AND :end AND (t.column.project.owner.username = :username OR EXISTS (SELECT 1 FROM t.column.project.members m WHERE m.username = :username))")
    Page<Task> findByDueDateBetweenAndColumnProjectOwnerUsername(LocalDate start, LocalDate end, String username, Pageable pageable);

    @Query("SELECT t FROM Task t WHERE LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) AND (t.column.project.owner.username = :username OR EXISTS (SELECT 1 FROM t.column.project.members m WHERE m.username = :username))")
    Page<Task> findByTitleContainingIgnoreCaseAndColumnProjectOwnerUsername(String keyword, String username, Pageable pageable);

    List<Task> findByProjectId(Long projectId);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.dueDate < :now AND t.status != 'COMPLETED'")
    Long getOverdueTaskCount(@Param("now") LocalDate now);

    @Query("SELECT t FROM Task t WHERE t.dueDate <= :dueDate AND t.status != 'COMPLETED'")
    List<Task> findTasksDueSoon(@Param("dueDate") LocalDate dueDate);

    @Query("SELECT t FROM Task t WHERE t.dueDate < :now AND t.status != 'COMPLETED'")
    List<Task> findOverdueTasks(@Param("now") LocalDate now);

    @Query("SELECT t FROM Task t WHERE t.dueDate < CURRENT_DATE AND t.status != 'COMPLETED'")
    List<Task> findOverdueTasks();
}
