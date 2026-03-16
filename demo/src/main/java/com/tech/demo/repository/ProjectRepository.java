package com.tech.demo.repository;

import com.tech.demo.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    // All projects for a user (paginated)
    Page<Project> findByOwnerUsername(String username, Pageable pageable);

    // Search by name keyword
    Page<Project> findByNameContainingIgnoreCaseAndOwnerUsername(String keyword, String username, Pageable pageable);

    // Search by creation date range
    Page<Project> findByCreatedAtBetweenAndOwnerUsername(LocalDateTime start, LocalDateTime end, String username, Pageable pageable);
}
