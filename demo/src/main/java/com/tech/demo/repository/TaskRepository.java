package com.tech.demo.repository;

import com.tech.demo.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface TaskRepository extends JpaRepository<Task, Long> {
    // All tasks for a user (paginated)
    Page<Task> findByColumnProjectOwnerUsername(String username, Pageable pageable);

    // Search by status
    Page<Task> findByStatusAndColumnProjectOwnerUsername(String status, String username, Pageable pageable);

    // Search by priority
    Page<Task> findByPriorityAndColumnProjectOwnerUsername(Integer priority, String username, Pageable pageable);

    // Search by due date range
    Page<Task> findByDueDateBetweenAndColumnProjectOwnerUsername(LocalDate start, LocalDate end, String username, Pageable pageable);

    // Search by title containing keyword
    Page<Task> findByTitleContainingIgnoreCaseAndColumnProjectOwnerUsername(String keyword, String username, Pageable pageable);
}
