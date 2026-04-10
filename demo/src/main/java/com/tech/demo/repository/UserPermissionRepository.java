package com.tech.demo.repository;

import com.tech.demo.model.UserPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserPermissionRepository extends JpaRepository<UserPermission, Long> {
    
    @Query("SELECT COUNT(up) > 0 FROM UserPermission up WHERE up.user.id = :userId AND up.permission.name = :permissionName AND (up.project.id = :projectId OR up.project IS NULL)")
    boolean existsByUserIdAndPermissionNameAndProjectId(@Param("userId") Long userId, 
                                                      @Param("permissionName") String permissionName, 
                                                      @Param("projectId") Long projectId);
    
    List<UserPermission> findByUserId(Long userId);
    
    List<UserPermission> findByProjectId(Long projectId);
}
