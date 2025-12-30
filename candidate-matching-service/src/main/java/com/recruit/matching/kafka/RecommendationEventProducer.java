package com.recruit.matching.kafka;

import com.recruit.matching.entity.Recommendation;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Kafka Producer for recommendation events
 * Sends "recommendation.created" events to Kafka topic
 */
@Slf4j
@Component
public class RecommendationEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topicName;

    public RecommendationEventProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${kafka.topic.recommendation-created:recommendation.created}") String topicName) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.topicName = topicName;
    }

    /**
     * Sends a recommendation.created event to Kafka
     * 
     * @param recommendation The recommendation entity to send
     */
    public void sendRecommendationCreatedEvent(Recommendation recommendation) {
        try {
            RecommendationEvent event = RecommendationEvent.builder()
                    .recommendationId(recommendation.getId())
                    .candidateId(recommendation.getCandidateId())
                    .jobId(recommendation.getJobId())
                    .matchScore(recommendation.getMatchScore())
                    .rank(recommendation.getRank())
                    .matchingReasons(recommendation.getMatchingReasons())
                    .createdAt(recommendation.getCreatedAt())
                    .build();

            String eventJson = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(topicName, recommendation.getId().toString(), eventJson);
            
            log.info("Sent recommendation.created event for recommendation: {}", recommendation.getId());
        } catch (Exception e) {
            log.error("Failed to send recommendation.created event for recommendation: {}", 
                    recommendation.getId(), e);
            throw new RuntimeException("Failed to send Kafka event", e);
        }
    }
}

