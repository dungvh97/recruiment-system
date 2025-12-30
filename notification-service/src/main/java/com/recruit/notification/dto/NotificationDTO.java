package com.recruit.notification.dto;

import com.recruit.notification.entity.Notification;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationDTO {
    private UUID id;
    
    @NotBlank(message = "User ID is required")
    private String userId;
    
    @NotBlank(message = "Title is required")
    private String title;
    
    @NotBlank(message = "Message is required")
    private String message;
    
    @NotNull(message = "Type is required")
    private Notification.NotificationType type;
    
    @NotNull(message = "Status is required")
    private Notification.NotificationStatus status;
    
    private OffsetDateTime createdAt;
    
    private OffsetDateTime readAt;
    
    private OffsetDateTime sentAt;
}

