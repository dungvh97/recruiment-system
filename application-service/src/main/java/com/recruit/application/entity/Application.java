package com.recruit.application.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "applications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Application {
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @Column(nullable = false)
    private UUID jobId; // reference to job service

    @Column(nullable = false)
    private UUID candidateId; // reference to candidate service

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status;

    @Column(columnDefinition = "text")
    private String coverLetter;

    @Column(columnDefinition = "text")
    private String notes; // recruiter notes

    private OffsetDateTime appliedAt;

    private OffsetDateTime viewedAt;

    private OffsetDateTime updatedAt;

    public enum ApplicationStatus {
        APPLIED,
        VIEWED,
        SHORTLISTED,
        REJECTED,
        HIRED,
        WITHDRAWN
    }
}

