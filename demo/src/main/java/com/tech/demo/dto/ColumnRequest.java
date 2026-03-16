package com.tech.demo.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ColumnRequest {
    // Getters and setters
    private String name;
    private Integer position;
    private Long projectId;

}
