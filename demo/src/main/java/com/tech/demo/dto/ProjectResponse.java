package com.tech.demo.dto;

import java.util.List;

public class ProjectResponse {
    private Long id;
    private String name;
    private String description;
    private Long ownerId;
    private List<ColumnResponse> columns;
    private List<UserResponse> members;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public List<ColumnResponse> getColumns() {
        return columns;
    }

    public void setColumns(List<ColumnResponse> columns) {
        this.columns = columns;
    }

    public List<UserResponse> getMembers() {
        return members;
    }

    public void setMembers(List<UserResponse> members) {
        this.members = members;
    }
}
