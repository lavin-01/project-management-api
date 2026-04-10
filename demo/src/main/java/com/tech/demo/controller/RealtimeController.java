package com.tech.demo.controller;

import com.tech.demo.dto.NotificationDTO;
import com.tech.demo.dto.TaskCreatedEvent;
import com.tech.demo.dto.UserJoinedEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class RealtimeController {

    private final SimpMessagingTemplate messagingTemplate;

    @Autowired
    public RealtimeController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @EventListener
    public void handleTaskCreated(TaskCreatedEvent event) {
        // Broadcast to everyone listening to this project's tasks
        messagingTemplate.convertAndSend(
            "/topic/project/" + event.getProjectId() + "/tasks", 
            event
        );
        
        // Send private notification to assignee if exists
        if (event.getAssigneeUsername() != null) {
            messagingTemplate.convertAndSendToUser(
                event.getAssigneeUsername(),
                "/queue/notifications",
                new NotificationDTO("Task Assigned", "You have been assigned to: " + event.getTaskTitle())
            );
        }
    }

    @MessageMapping("/project/{projectId}/join")
    public void joinProject(@DestinationVariable String projectId, 
                           SimpMessageHeaderAccessor headerAccessor) {
        String username = headerAccessor.getUser() != null ? headerAccessor.getUser().getName() : "Anonymous";
        
        // Notify others in the project room that a user has joined
        messagingTemplate.convertAndSend("/topic/project/" + projectId + "/users", 
            new UserJoinedEvent(username));
    }
}
