package com.recruit.matching.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Candidate entity for matching service
 * Includes all fields needed for job matching algorithm
 */
@Entity
@Table(name = "candidates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Candidate {
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    @Column(columnDefinition = "text")
    private String skills; // comma-separated skills

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private CandidateStatus status;

    private Integer yearsOfExperience;

    @Column(columnDefinition = "text")
    private String jobPreferences; // optional: JSON string or text

    private String avatarUrl;
    private String cvUrl;

    private OffsetDateTime createdAt;

    public enum CandidateStatus {
        ACTIVE,
        INACTIVE,
        ARCHIVED
    }
}

