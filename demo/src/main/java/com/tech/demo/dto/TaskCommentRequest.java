package com.tech.demo.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Set;

public class TaskCommentRequest {
    @NotBlank(message = "Comment content cannot be empty")
    private String content;
    private Set<Long> mentionUserIds;

    // Getters and Setters
    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Set<Long> getMentionUserIds() {
        return mentionUserIds;
    }

    public void setMentionUserIds(Set<Long> mentionUserIds) {
        this.mentionUserIds = mentionUserIds;
    }
}
