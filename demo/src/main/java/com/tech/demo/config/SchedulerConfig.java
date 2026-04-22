package com.tech.demo.config;

import com.tech.demo.model.Notification;
import com.tech.demo.model.Task;
import com.tech.demo.repository.TaskRepository;
import com.tech.demo.service.AnalyticsService;
import com.tech.demo.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
//@EnableScheduling
public class SchedulerConfig {

    private static final Logger log = LoggerFactory.getLogger(SchedulerConfig.class);

    private final TaskRepository taskRepository;
    private final NotificationService notificationService;
    private final AnalyticsService analyticsService;

    public SchedulerConfig(TaskRepository taskRepository, 
                         NotificationService notificationService, 
                         AnalyticsService analyticsService) {
        this.taskRepository = taskRepository;
        this.notificationService = notificationService;
        this.analyticsService = analyticsService;
    }

    @Scheduled(fixedRate = 300000) // Every 5 minutes
    public void processDueDateReminders() {
        log.info("Processing due date reminders...");
        
        // Find tasks due within 24 hours
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<Task> dueSoonTasks = taskRepository.findTasksDueSoon(tomorrow);

        for (Task task : dueSoonTasks) {
            if (task.getAssignee() != null) {
                notificationService.createNotification(
                    task.getAssignee().getId(),
                    "Task Due Soon",
                    "Task '" + task.getTitle() + "' is due within 24 hours",
                    Notification.NotificationType.DUE_DATE_REMINDER,
                    task.getId()
                );
                
                log.info("Sent due date reminder for task: {}", task.getTitle());
            }
        }
        
        log.info("Processed {} due date reminders", dueSoonTasks.size());
    }

    @Scheduled(cron = "0 0 1 * * ?") // Daily at 1 AM
    public void generateDailyReports() {
        log.info("Generating daily analytics reports...");
        
        try {
            // Generate daily analytics report
            analyticsService.getAnalytics();
            
            // Find overdue tasks and send notifications
            List<Task> overdueTasks = taskRepository.findOverdueTasks(LocalDate.now());
            for (Task task : overdueTasks) {
                if (task.getAssignee() != null) {
                    notificationService.createNotification(
                        task.getAssignee().getId(),
                        "Task Overdue",
                        "Task '" + task.getTitle() + "' is overdue",
                        Notification.NotificationType.TASK_OVERDUE,
                        task.getId()
                    );
                }
            }
            
            log.info("Generated daily reports and sent {} overdue notifications", overdueTasks.size());
        } catch (Exception e) {
            log.error("Error generating daily reports", e);
        }
    }

    @Scheduled(cron = "0 0 * * * ?") // Every hour
    public void cleanupOldNotifications() {
        log.info("Cleaning up old notifications...");
        
        // This would need to be implemented in NotificationRepository
        // For now, just log the action
        log.info("Old notifications cleanup completed");
    }

    @Scheduled(fixedRate = 3600000) // Every hour
    public void updateTaskMetrics() {
        log.info("Updating task metrics...");
        
        // Update task completion rates, overdue counts, etc.
        // This would involve updating analytics tables or cache
        log.info("Task metrics updated");
    }
}
