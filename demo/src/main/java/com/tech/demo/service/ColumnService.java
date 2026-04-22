package com.tech.demo.service;

import com.tech.demo.dto.ColumnRequest;
import com.tech.demo.dto.ColumnResponse;
import com.tech.demo.mapper.DtoMapper;
import com.tech.demo.model.ColumnEntity;
import com.tech.demo.model.Project;
import com.tech.demo.repository.ColumnRepository;
import com.tech.demo.repository.ProjectRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ColumnService {
    private final ColumnRepository columnRepository;
    private final ProjectRepository projectRepository;
    private static final String COLUMN_NOT_FOUND = "Column not found";

    public ColumnService(ColumnRepository columnRepository, ProjectRepository projectRepository) {
        this.columnRepository = columnRepository;
        this.projectRepository = projectRepository;
    }

    private boolean userHasProjectAccess(Project project, String username) {
        if (project == null || username == null) return false;
        if (project.getOwner() != null && project.getOwner().getUsername().equals(username)) {
            return true;
        }
        return project.getMembers() != null && project.getMembers().stream()
                .anyMatch(member -> member.getUsername().equals(username));
    }

    public ColumnResponse createColumn(ColumnRequest request, String username) {
        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new RuntimeException("Project not found"));
        if (!userHasProjectAccess(project, username)) {
            throw new AccessDeniedException("Not your project");
        }
        ColumnEntity column = DtoMapper.toColumnEntity(request, project);
        return DtoMapper.toColumnResponse(columnRepository.save(column));
    }

    public List<ColumnResponse> getAllColumns(String username) {
        return columnRepository.findAll().stream()
                .filter(c -> userHasProjectAccess(c.getProject(), username))
                .map(DtoMapper::toColumnResponse)
                .collect(Collectors.toList());
    }

    public ColumnResponse getColumnById(Long id, String username) {
        ColumnEntity column = columnRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(COLUMN_NOT_FOUND));
        if (!userHasProjectAccess(column.getProject(), username)) {
            throw new AccessDeniedException("Not your column");
        }
        return DtoMapper.toColumnResponse(column);
    }

    public ColumnResponse updateColumn(Long id, ColumnRequest request, String username) {
        ColumnEntity column = columnRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(COLUMN_NOT_FOUND));
        if (!column.getProject().getOwner().getUsername().equals(username)) {
            throw new AccessDeniedException("Not your column");
        }
        column.setName(request.getName());
        column.setPosition(request.getPosition());
        return DtoMapper.toColumnResponse(columnRepository.save(column));
    }

    public void deleteColumn(Long id, String username) {
        ColumnEntity column = columnRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(COLUMN_NOT_FOUND));
        if (!column.getProject().getOwner().getUsername().equals(username)) {
            throw new AccessDeniedException("Not your column");
        }
    }
}