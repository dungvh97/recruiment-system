package com.recruit.user.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import com.recruit.user.dto.UserDTO;
import com.recruit.user.entity.User;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

    UserDTO toDto(User e);
    User toEntity(UserDTO dto);
}

