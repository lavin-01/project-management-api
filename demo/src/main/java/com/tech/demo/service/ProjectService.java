package com.tech.demo.service;

import com.tech.demo.dto.ProjectRequest;
import com.tech.demo.dto.ProjectResponse;
import com.tech.demo.mapper.DtoMapper;
import com.tech.demo.model.Project;
import com.tech.demo.model.User;
import com.tech.demo.repository.ProjectRepository;
import com.tech.demo.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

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

    public ProjectResponse getProjectById(Long id, String username) {
        Project project = getProjectByIdEntity(id, username);
        return DtoMapper.toProjectResponse(project);
    }

    public ProjectResponse updateProject(Long id, ProjectRequest request, String username) {
        Project project = getProjectByIdEntity(id, username);
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        return DtoMapper.toProjectResponse(projectRepository.save(project));
    }

    public void deleteProject(Long id, String username) {
        Project project = getProjectByIdEntity(id, username);
        projectRepository.delete(project);
    }

    public Page<ProjectResponse> getAllProjects(String username, Pageable pageable) {
        return projectRepository.findByOwnerUsername(username, pageable).map(DtoMapper::toProjectResponse);
    }

    private Project getProjectByIdEntity(Long id, String username) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        if (!project.getOwner().getUsername().equals(username)) {
            throw new AccessDeniedException("Not your project");
        }
        return project;
    }
}
