package com.tech.demo.service;

import com.tech.demo.dto.ProjectRequest;
import com.tech.demo.dto.ProjectResponse;
import com.tech.demo.dto.UserResponse;
import com.tech.demo.mapper.DtoMapper;
import com.tech.demo.model.Project;
import com.tech.demo.model.User;
import com.tech.demo.repository.ProjectRepository;
import com.tech.demo.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ProjectService(ProjectRepository projectRepository, UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    public ProjectResponse createProject(ProjectRequest request, String username) {
        User owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Project project = DtoMapper.toProjectEntity(request, owner);
        return DtoMapper.toProjectResponse(projectRepository.save(project));
    }

    public Page<ProjectResponse> searchProjects(String username, String keyword, LocalDateTime start, LocalDateTime end, Pageable pageable) {
        Page<Project> projects;
        if (keyword != null && !keyword.isEmpty()) {
            projects = projectRepository.findByNameContainingIgnoreCaseAndOwnerUsername(keyword, username, pageable);
        } else if (start != null && end != null) {
            projects = projectRepository.findByCreatedAtBetweenAndOwnerUsername(start, end, username, pageable);
        } else {
            projects = projectRepository.findByOwnerUsername(username, pageable);
        }
        return projects.map(DtoMapper::toProjectResponse);
    }

    @Cacheable(value = "projects", key = "#id")
    public ProjectResponse getProjectById(Long id, String username, boolean isAdmin) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        
        boolean isOwner = project.getOwner().getUsername().equals(username);
        boolean isMember = project.getMembers().stream().anyMatch(m -> m.getUsername().equals(username));

        if (!isOwner && !isMember && !isAdmin) {
            throw new AccessDeniedException("Not your project");
        }
        return DtoMapper.toProjectResponse(project);
    }

    @CacheEvict(value = "projects", key = "#id")
    public ProjectResponse updateProject(Long id, ProjectRequest request, String username) {
        Project project = getProjectIfOwner(id, username);
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        return DtoMapper.toProjectResponse(projectRepository.save(project));
    }

    public void deleteProject(Long id, String username) {
        Project project = getProjectIfOwner(id, username);
        projectRepository.delete(project);
    }

    public Page<ProjectResponse> getAllProjects(String username, boolean isAdmin, Pageable pageable) {
        if (isAdmin) {
            return projectRepository.findAll(pageable).map(DtoMapper::toProjectResponse);
        } else {
            return projectRepository.findByOwnerUsernameOrMembersUsername(username, username, pageable).map(DtoMapper::toProjectResponse);
        }
    }

    // New methods for members

    @Transactional
    public void addMember(Long projectId, Long userId, String username) {
        Project project = getProjectIfOwner(projectId, username);
        User userToAdd = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        project.getMembers().add(userToAdd);
        projectRepository.save(project);
    }

    @Transactional
    public void removeMember(Long projectId, Long userId, String username) {
        Project project = getProjectIfOwner(projectId, username);
        User userToRemove = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        project.getMembers().remove(userToRemove);
        projectRepository.save(project);
    }

    public Set<UserResponse> getMembers(Long projectId, String username) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        boolean isOwner = project.getOwner().getUsername().equals(username);
        boolean isMember = project.getMembers().stream().anyMatch(m -> m.getUsername().equals(username));
        
        // We need to check admin access here too, but getMembers signature doesn't have isAdmin.
        // I'll fetch user roles here or just allow owner/member for now.
        // User asked "admins should be able to see all other projects". Seeing members is part of seeing project.
        // So I'll fetch user to check admin role if not owner/member.

        if (!isOwner && !isMember) {
             User user = userRepository.findByUsername(username).orElseThrow();
             boolean isAdmin = user.getRoles().stream().anyMatch(r -> r.name().equals("ROLE_ADMIN"));
             if (!isAdmin) {
                 throw new AccessDeniedException("Access denied");
             }
        }

        return project.getMembers().stream()
                .map(DtoMapper::toUserResponse)
                .collect(Collectors.toSet());
    }

    public Page<ProjectResponse> getMyProjects(String username, Pageable pageable) {
        return projectRepository.findByOwnerUsernameOrMembersUsername(username, username, pageable)
                .map(DtoMapper::toProjectResponse);
    }

    private Project getProjectIfOwner(Long id, String username) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        if (!project.getOwner().getUsername().equals(username)) {
            throw new AccessDeniedException("Not your project");
        }
        return project;
    }
}
