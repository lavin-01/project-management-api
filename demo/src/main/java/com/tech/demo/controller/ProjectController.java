package com.tech.demo.controller;

import com.tech.demo.dto.ProjectRequest;
import com.tech.demo.dto.ProjectResponse;
import com.tech.demo.dto.UserResponse;
import com.tech.demo.service.ProjectService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.Set;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    public ProjectResponse createProject(@RequestBody ProjectRequest request, Authentication authentication) {
        String username = authentication.getName(); // comes from JWT
        return projectService.createProject(request, username);
    }

    @GetMapping("/search")
    public Page<ProjectResponse> searchProjects(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
            Authentication authentication,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        String username = authentication.getName();
        return projectService.searchProjects(username, keyword, start, end, pageable);
    }

    @GetMapping("/{id}")
    public ProjectResponse getProjectById(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return projectService.getProjectById(id, username, isAdmin);
    }

    @GetMapping
    public Page<ProjectResponse> getAllProjects(
            Authentication authentication,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        String username = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return projectService.getAllProjects(username, isAdmin, pageable);
    }

    @GetMapping("/my")
    public Page<ProjectResponse> getMyProjects(
            Authentication authentication,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        String username = authentication.getName();
        return projectService.getMyProjects(username, pageable);
    }

    @PutMapping("/{id}")
    public ProjectResponse updateProject(@PathVariable Long id, @RequestBody ProjectRequest request, Authentication authentication) {
        String username = authentication.getName();
        return projectService.updateProject(id, request, username);
    }

    @DeleteMapping("/{id}")
    public void deleteProject(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        projectService.deleteProject(id, username);
    }

    // --- Member Management ---

    @PostMapping("/{projectId}/members/{userId}")
    public void addMember(@PathVariable Long projectId, @PathVariable Long userId, Authentication authentication) {
        projectService.addMember(projectId, userId, authentication.getName());
    }

    @DeleteMapping("/{projectId}/members/{userId}")
    public void removeMember(@PathVariable Long projectId, @PathVariable Long userId, Authentication authentication) {
        projectService.removeMember(projectId, userId, authentication.getName());
    }

    @GetMapping("/{projectId}/members")
    public Set<UserResponse> getMembers(@PathVariable Long projectId, Authentication authentication) {
        return projectService.getMembers(projectId, authentication.getName());
    }
}
