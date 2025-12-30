package com.recruit.notification.listener;

import com.recruit.notification.dto.NotificationDTO;
import com.recruit.notification.entity.Notification;
import com.recruit.notification.service.NotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationEventListener {
    private final NotificationService notificationService;

    public NotificationEventListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "applications.created", groupId = "notification-service")
    public void handleApplicationCreated(String message) {
        // Parse message and create notification
        // Example: Create notification for recruiter when application is created
        // This is a simplified version - in production, parse JSON properly
        NotificationDTO notification = NotificationDTO.builder()
            .userId("recruiter-id") // Extract from message
            .title("New Application Received")
            .message("A new application has been submitted for your job posting")
            .type(Notification.NotificationType.IN_APP)
            .status(Notification.NotificationStatus.PENDING)
            .build();
        notificationService.create(notification);
    }

    @KafkaListener(topics = "jobs.created", groupId = "notification-service")
    public void handleJobCreated(String message) {
        // Handle job created event
        // Could notify job seekers about new opportunities
    }
}

