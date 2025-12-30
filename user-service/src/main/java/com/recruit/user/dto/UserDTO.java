package com.recruit.user.dto;

import com.recruit.user.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    private UUID id;
    
    @NotBlank(message = "Username is required")
    private String username;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;
    
    @NotBlank(message = "Password is required")
    private String password; // should not be returned in responses
    
    private User.Role role;
    
    private Boolean active;
    
    private OffsetDateTime createdAt;
    
    private OffsetDateTime lastLoginAt;
}

