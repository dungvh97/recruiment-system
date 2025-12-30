package com.recruit.user.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password; // should be encrypted

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role; // JOB_SEEKER, RECRUITER, ADMIN

    @Column(nullable = false)
    private Boolean active;

    private OffsetDateTime createdAt;

    private OffsetDateTime lastLoginAt;

    public enum Role {
        JOB_SEEKER,
        RECRUITER,
        ADMIN
    }
}

