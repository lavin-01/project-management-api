package com.tech.demo.dto;

public class UserJoinedEvent {
    private String username;

    public UserJoinedEvent() {}

    public UserJoinedEvent(String username) {
        this.username = username;
    }

    // Getters and Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
