package com.recruit.notification.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recruit.notification.entity.Notification;
import com.recruit.notification.entity.Notification.NotificationStatus;
import com.recruit.notification.entity.Notification.NotificationType;

import java.util.List;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    List<Notification> findByUserId(String userId);
    List<Notification> findByUserIdAndStatus(String userId, NotificationStatus status);
    List<Notification> findByType(NotificationType type);
    List<Notification> findByStatus(NotificationStatus status);
    long countByUserIdAndStatus(String userId, NotificationStatus status);
}

