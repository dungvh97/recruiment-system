package com.recruit.notification.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import com.recruit.notification.dto.NotificationDTO;
import com.recruit.notification.entity.Notification;

@Mapper(componentModel = "spring")
public interface NotificationMapper {
    NotificationMapper INSTANCE = Mappers.getMapper(NotificationMapper.class);

    NotificationDTO toDto(Notification e);
    Notification toEntity(NotificationDTO dto);
}

