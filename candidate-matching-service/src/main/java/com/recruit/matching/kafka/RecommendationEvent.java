package com.recruit.matching.kafka;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Kafka event DTO for recommendation.created events
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecommendationEvent {
    private UUID recommendationId;
    private UUID candidateId;
    private UUID jobId;
    private Integer matchScore;
    private Integer rank;
    private String matchingReasons;
    private OffsetDateTime createdAt;
}

