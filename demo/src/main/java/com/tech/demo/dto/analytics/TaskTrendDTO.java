package com.tech.demo.dto.analytics;

import java.time.LocalDate;

public class TaskTrendDTO {
    private LocalDate date;
    private Long count;

    public TaskTrendDTO() {}

    public TaskTrendDTO(LocalDate date, Long count) {
        this.date = date;
        this.count = count;
    }

    // Getters and Setters
    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }
}
