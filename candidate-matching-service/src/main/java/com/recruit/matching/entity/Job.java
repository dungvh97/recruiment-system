package com.recruit.matching.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Job entity for matching service
 * Includes all fields needed for matching algorithm
 */
@Entity
@Table(name = "jobs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Job {
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String companyId;

    @Column(columnDefinition = "text")
    private String description;

    @Column(nullable = false)
    private String location;

    @Column(columnDefinition = "text")
    private String requiredSkills; // comma-separated required skills

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JobLevel jobLevel;

    @Column(nullable = false)
    private Integer requiredExperience; // minimum years of experience required

    private BigDecimal salaryMin;
    private BigDecimal salaryMax;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JobStatus status;

    private String imageUrl;
    private Integer vacancyCount;
    private Integer appliedCount;

    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private OffsetDateTime closedAt;

    public enum JobStatus {
        DRAFT,
        PUBLISHED,
        CLOSED,
        CANCELLED
    }

    public enum JobLevel {
        ENTRY,
        JUNIOR,
        MID,
        SENIOR,
        LEAD,
        PRINCIPAL
    }
}

