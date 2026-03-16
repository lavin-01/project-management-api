package com.tech.demo.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ColumnResponse {
    // Getters and setters
    private Long id;
    private String name;
    private Integer position;
    private Long projectId;

}
