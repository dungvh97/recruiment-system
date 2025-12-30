package com.recruit.application.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import com.recruit.application.dto.ApplicationDTO;
import com.recruit.application.entity.Application;

@Mapper(componentModel = "spring")
public interface ApplicationMapper {
    ApplicationMapper INSTANCE = Mappers.getMapper(ApplicationMapper.class);

    ApplicationDTO toDto(Application e);
    Application toEntity(ApplicationDTO dto);
}

