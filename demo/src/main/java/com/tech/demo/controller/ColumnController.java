package com.tech.demo.controller;

import com.tech.demo.dto.ColumnRequest;
import com.tech.demo.dto.ColumnResponse;
import com.tech.demo.service.ColumnService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/columns")
public class ColumnController {
    private final ColumnService columnService;

    public ColumnController(ColumnService columnService) {
        this.columnService = columnService;
    }

    @PostMapping
    public ColumnResponse createColumn(@RequestBody ColumnRequest request, Authentication authentication) {
        String username = authentication.getName();
        return columnService.createColumn(request, username);
    }

    @GetMapping
    public List<ColumnResponse> getAllColumns(Authentication authentication) {
        String username = authentication.getName();
        return columnService.getAllColumns(username);
    }

    @GetMapping("/{id}")
    public ColumnResponse getColumnById(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        return columnService.getColumnById(id, username);
    }

    @PutMapping("/{id}")
    public ColumnResponse updateColumn(@PathVariable Long id, @RequestBody ColumnRequest request, Authentication authentication) {
        String username = authentication.getName();
        return columnService.updateColumn(id, request, username);
    }

    @DeleteMapping("/{id}")
    public void deleteColumn(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        columnService.deleteColumn(id, username);
    }
}
