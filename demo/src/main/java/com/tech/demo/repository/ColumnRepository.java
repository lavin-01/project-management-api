package com.tech.demo.repository;

import com.tech.demo.model.ColumnEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ColumnRepository extends JpaRepository<ColumnEntity, Long> {
    // All columns for a user (paginated)
    Page<ColumnEntity> findByProjectOwnerUsername(String username, Pageable pageable);

    // Search by name keyword
    Page<ColumnEntity> findByNameContainingIgnoreCaseAndProjectOwnerUsername(String keyword, String username, Pageable pageable);

    // Search by position
    Page<ColumnEntity> findByPositionAndProjectOwnerUsername(Integer position, String username, Pageable pageable);
}
