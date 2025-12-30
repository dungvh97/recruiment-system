package com.recruit.matching.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Recommendation entity
 * Stores the top 3 job recommendations for each candidate
 */
@Entity
@Table(name = "recommendations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Recommendation {
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @Column(nullable = false)
    private UUID candidateId;

    @Column(nullable = false)
    private UUID jobId;

    @Column(nullable = false)
    private Integer matchScore; // calculated matching score

    @Column(nullable = false)
    private Integer rank; // 1, 2, or 3 (top 3 recommendations)

    @Column(columnDefinition = "text")
    private String matchingReasons; // JSON string explaining why this job matches

    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;
}

