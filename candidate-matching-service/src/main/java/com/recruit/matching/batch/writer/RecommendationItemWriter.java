package com.recruit.matching.batch.writer;

import com.recruit.matching.entity.Recommendation;
import com.recruit.matching.kafka.RecommendationEventProducer;
import com.recruit.matching.repository.RecommendationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Spring Batch ItemWriter
 * Writes recommendations to:
 * 1. Oracle Database (RECOMMENDATION table)
 * 2. Kafka topic (recommendation.created events)
 * 3. Elasticsearch (optional)
 */
@Slf4j
@Component
public class RecommendationItemWriter implements ItemWriter<List<Recommendation>> {

    private final RecommendationRepository recommendationRepository;
    private final RecommendationEventProducer kafkaProducer;
    // Optional: Add Elasticsearch service here if needed

    public RecommendationItemWriter(
            RecommendationRepository recommendationRepository,
            RecommendationEventProducer kafkaProducer) {
        this.recommendationRepository = recommendationRepository;
        this.kafkaProducer = kafkaProducer;
    }

    @Override
    public void write(List<? extends List<Recommendation>> items) throws Exception {
        log.info("Writing {} recommendation batches", items.size());

        for (List<Recommendation> recommendations : items) {
            if (recommendations == null || recommendations.isEmpty()) {
                continue;
            }

            // Step 1: Delete existing recommendations for these candidates
            // (to avoid duplicates when job runs multiple times)
            recommendations.stream()
                    .map(Recommendation::getCandidateId)
                    .distinct()
                    .forEach(candidateId -> {
                        recommendationRepository.deleteByCandidateId(candidateId);
                        log.debug("Deleted existing recommendations for candidate: {}", candidateId);
                    });

            // Step 2: Write to Oracle Database
            List<Recommendation> savedRecommendations = recommendationRepository.saveAll(recommendations);
            log.info("Saved {} recommendations to database", savedRecommendations.size());

            // Step 3: Send Kafka events for each recommendation
            for (Recommendation recommendation : savedRecommendations) {
                try {
                    kafkaProducer.sendRecommendationCreatedEvent(recommendation);
                    log.debug("Sent Kafka event for recommendation: {}", recommendation.getId());
                } catch (Exception e) {
                    log.error("Failed to send Kafka event for recommendation: {}", recommendation.getId(), e);
                    // Continue processing other recommendations even if Kafka fails
                }
            }

            // Step 4: Optional - Index to Elasticsearch
            // if (elasticsearchService != null) {
            //     elasticsearchService.indexRecommendations(savedRecommendations);
            // }
        }
    }
}

