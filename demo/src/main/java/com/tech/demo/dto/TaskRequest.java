package com.tech.demo.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
public class TaskRequest {
    // Getters and setters
    private String title;
    private String description;
    private Integer priority;
    private LocalDate dueDate;
    private Integer position;
    private String status;
    private String assignee;
    private Long columnId;

}
