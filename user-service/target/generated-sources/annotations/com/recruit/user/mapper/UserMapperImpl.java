package com.recruit.user.mapper;

import com.recruit.user.dto.UserDTO;
import com.recruit.user.entity.User;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-12-03T09:12:07+0700",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.44.0.v20251118-1623, environment: Java 21.0.9 (Eclipse Adoptium)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public UserDTO toDto(User e) {
        if ( e == null ) {
            return null;
        }

        UserDTO.UserDTOBuilder userDTO = UserDTO.builder();

        userDTO.active( e.getActive() );
        userDTO.createdAt( e.getCreatedAt() );
        userDTO.email( e.getEmail() );
        userDTO.id( e.getId() );
        userDTO.lastLoginAt( e.getLastLoginAt() );
        userDTO.password( e.getPassword() );
        userDTO.role( e.getRole() );
        userDTO.username( e.getUsername() );

        return userDTO.build();
    }

    @Override
    public User toEntity(UserDTO dto) {
        if ( dto == null ) {
            return null;
        }

        User.UserBuilder user = User.builder();

        user.active( dto.getActive() );
        user.createdAt( dto.getCreatedAt() );
        user.email( dto.getEmail() );
        user.id( dto.getId() );
        user.lastLoginAt( dto.getLastLoginAt() );
        user.password( dto.getPassword() );
        user.role( dto.getRole() );
        user.username( dto.getUsername() );

        return user.build();
    }
}
