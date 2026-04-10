package com.tech.demo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendNotificationEmail(String to, String subject, String message) {
        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setFrom(fromEmail);
            mailMessage.setTo(to);
            mailMessage.setSubject(subject);
            mailMessage.setText(message);
            
            mailSender.send(mailMessage);
        } catch (Exception e) {
            // Log error but don't throw to avoid breaking the main flow
            System.err.println("Failed to send email: " + e.getMessage());
        }
    }

    public void sendTaskAssignedEmail(String to, String taskTitle, String projectName) {
        String subject = "New Task Assigned: " + taskTitle;
        String message = String.format(
            "You have been assigned to a new task:\n\n" +
            "Task: %s\n" +
            "Project: %s\n\n" +
            "Please log in to your dashboard to view the task details.",
            taskTitle, projectName
        );
        sendNotificationEmail(to, subject, message);
    }

    public void sendDueDateReminderEmail(String to, String taskTitle, String dueDate) {
        String subject = "Task Due Soon: " + taskTitle;
        String message = String.format(
            "This is a reminder that your task is due soon:\n\n" +
            "Task: %s\n" +
            "Due Date: %s\n\n" +
            "Please complete the task before the due date.",
            taskTitle, dueDate
        );
        sendNotificationEmail(to, subject, message);
    }
}
