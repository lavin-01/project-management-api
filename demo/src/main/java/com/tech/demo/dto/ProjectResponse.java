package com.tech.demo.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class ProjectResponse {
    // Getters and setters
    private Long id;
    private String name;
    private String description;
    private Long ownerId;
    private List<ColumnResponse> columns; // optional if you want nested columns

}
