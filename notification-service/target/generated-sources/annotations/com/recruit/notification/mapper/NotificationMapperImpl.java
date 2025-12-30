package com.recruit.notification.mapper;

import com.recruit.notification.dto.NotificationDTO;
import com.recruit.notification.entity.Notification;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-12-03T09:12:06+0700",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.44.0.v20251118-1623, environment: Java 21.0.9 (Eclipse Adoptium)"
)
@Component
public class NotificationMapperImpl implements NotificationMapper {

    @Override
    public NotificationDTO toDto(Notification e) {
        if ( e == null ) {
            return null;
        }

        NotificationDTO.NotificationDTOBuilder notificationDTO = NotificationDTO.builder();

        notificationDTO.createdAt( e.getCreatedAt() );
        notificationDTO.id( e.getId() );
        notificationDTO.message( e.getMessage() );
        notificationDTO.readAt( e.getReadAt() );
        notificationDTO.sentAt( e.getSentAt() );
        notificationDTO.status( e.getStatus() );
        notificationDTO.title( e.getTitle() );
        notificationDTO.type( e.getType() );
        notificationDTO.userId( e.getUserId() );

        return notificationDTO.build();
    }

    @Override
    public Notification toEntity(NotificationDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Notification.NotificationBuilder notification = Notification.builder();

        notification.createdAt( dto.getCreatedAt() );
        notification.id( dto.getId() );
        notification.message( dto.getMessage() );
        notification.readAt( dto.getReadAt() );
        notification.sentAt( dto.getSentAt() );
        notification.status( dto.getStatus() );
        notification.title( dto.getTitle() );
        notification.type( dto.getType() );
        notification.userId( dto.getUserId() );

        return notification.build();
    }
}
