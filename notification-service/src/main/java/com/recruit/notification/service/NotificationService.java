package com.recruit.notification.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recruit.notification.dto.NotificationDTO;
import com.recruit.notification.entity.Notification;
import com.recruit.notification.mapper.NotificationMapper;
import com.recruit.notification.repository.NotificationRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class NotificationService {
    private final NotificationRepository repo;
    private final NotificationMapper mapper;
    private final Optional<JavaMailSender> mailSender;

    public NotificationService(NotificationRepository repo, NotificationMapper mapper, Optional<JavaMailSender> mailSender) {
        this.repo = repo;
        this.mapper = mapper;
        this.mailSender = mailSender;
    }

    @Transactional
    public NotificationDTO create(NotificationDTO dto) {
        Notification entity = mapper.toEntity(dto);
        entity.setId(UUID.randomUUID());
        entity.setCreatedAt(OffsetDateTime.now());
        if (entity.getStatus() == null) {
            entity.setStatus(Notification.NotificationStatus.PENDING);
        }
        Notification saved = repo.save(entity);
        
        // Send notification asynchronously based on type
        sendNotification(saved);
        
        return mapper.toDto(saved);
    }

    private void sendNotification(Notification notification) {
        try {
            switch (notification.getType()) {
                case EMAIL:
                    sendEmail(notification);
                    break;
                case IN_APP:
                    // In-app notifications are already stored, just mark as sent
                    notification.setStatus(Notification.NotificationStatus.SENT);
                    notification.setSentAt(OffsetDateTime.now());
                    repo.save(notification);
                    break;
                case PUSH:
                    // TODO: Implement push notification
                    notification.setStatus(Notification.NotificationStatus.SENT);
                    notification.setSentAt(OffsetDateTime.now());
                    repo.save(notification);
                    break;
                case WEBHOOK:
                    // TODO: Implement webhook
                    notification.setStatus(Notification.NotificationStatus.SENT);
                    notification.setSentAt(OffsetDateTime.now());
                    repo.save(notification);
                    break;
            }
        } catch (Exception e) {
            notification.setStatus(Notification.NotificationStatus.FAILED);
            repo.save(notification);
            throw new RuntimeException("Failed to send notification", e);
        }
    }

    private void sendEmail(Notification notification) {
        if (mailSender.isEmpty()) {
            // Mail sender not configured, mark as failed
            notification.setStatus(Notification.NotificationStatus.FAILED);
            repo.save(notification);
            return;
        }
        
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(notification.getUserId()); // In real app, get email from user service
            message.setSubject(notification.getTitle());
            message.setText(notification.getMessage());
            mailSender.get().send(message);
            
            notification.setStatus(Notification.NotificationStatus.SENT);
            notification.setSentAt(OffsetDateTime.now());
            repo.save(notification);
        } catch (Exception e) {
            notification.setStatus(Notification.NotificationStatus.FAILED);
            repo.save(notification);
            throw new RuntimeException("Failed to send email", e);
        }
    }

    @Transactional(readOnly = true)
    public NotificationDTO getById(UUID id) {
        return repo.findById(id).map(mapper::toDto).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<NotificationDTO> getByUserId(String userId) {
        return repo.findByUserId(userId).stream().map(mapper::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<NotificationDTO> getUnreadByUserId(String userId) {
        return repo.findByUserIdAndStatus(userId, Notification.NotificationStatus.SENT).stream()
            .map(mapper::toDto)
            .collect(Collectors.toList());
    }

    @Transactional
    public NotificationDTO markAsRead(UUID id) {
        Notification entity = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        entity.setStatus(Notification.NotificationStatus.READ);
        entity.setReadAt(OffsetDateTime.now());
        Notification saved = repo.save(entity);
        return mapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(String userId) {
        return repo.countByUserIdAndStatus(userId, Notification.NotificationStatus.SENT);
    }
}

