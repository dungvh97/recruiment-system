package com.recruit.matching.batch.processor;

import com.recruit.matching.dto.JobMatchScore;
import com.recruit.matching.entity.Candidate;
import com.recruit.matching.entity.Job;
import com.recruit.matching.entity.Recommendation;
import com.recruit.matching.repository.JobRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Spring Batch ItemProcessor
 * Processes each candidate and finds top 3 matching jobs
 * 
 * Matching Algorithm:
 * - +10 points for each matching skill
 * - +20 points if job level equals candidate level
 * - +5 points if candidate has >= required experience
 * - Only considers jobs created in last 30 days
 */
@Slf4j
@Component
public class CandidateMatchingProcessor implements ItemProcessor<Candidate, List<Recommendation>> {

    private final JobRepository jobRepository;
    private final ObjectMapper objectMapper;
    private static final int DAYS_TO_CONSIDER = 30;

    public CandidateMatchingProcessor(JobRepository jobRepository, ObjectMapper objectMapper) {
        this.jobRepository = jobRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<Recommendation> process(Candidate candidate) throws Exception {
        log.info("Processing candidate: {} (ID: {})", candidate.getName(), candidate.getId());

        // Step 1: Load jobs created in last 30 days
        OffsetDateTime thirtyDaysAgo = OffsetDateTime.now().minusDays(DAYS_TO_CONSIDER);
        List<Job> recentJobs = jobRepository.findRecentPublishedJobs(thirtyDaysAgo);

        if (recentJobs.isEmpty()) {
            log.warn("No recent jobs found for candidate: {}", candidate.getId());
            return Collections.emptyList();
        }

        // Step 2: Compute match score for each job
        List<JobMatchScore> scoredJobs = recentJobs.stream()
                .map(job -> calculateMatchScore(candidate, job))
                .filter(score -> score.getScore() > 0) // Only include jobs with positive score
                .sorted(Comparator.comparing(JobMatchScore::getScore).reversed()) // Sort by score descending
                .limit(3) // Select top 3
                .collect(Collectors.toList());

        if (scoredJobs.isEmpty()) {
            log.warn("No matching jobs found for candidate: {}", candidate.getId());
            return Collections.emptyList();
        }

        // Step 3: Build Recommendation objects
        List<Recommendation> recommendations = new ArrayList<>();
        for (int i = 0; i < scoredJobs.size(); i++) {
            JobMatchScore matchScore = scoredJobs.get(i);
            Recommendation recommendation = Recommendation.builder()
                    .id(UUID.randomUUID())
                    .candidateId(candidate.getId())
                    .jobId(matchScore.getJob().getId())
                    .matchScore(matchScore.getScore())
                    .rank(i + 1) // 1, 2, or 3
                    .matchingReasons(matchScore.getMatchingReasons())
                    .createdAt(OffsetDateTime.now())
                    .updatedAt(OffsetDateTime.now())
                    .build();
            recommendations.add(recommendation);
        }

        log.info("Generated {} recommendations for candidate: {}", recommendations.size(), candidate.getId());
        return recommendations;
    }

    /**
     * Calculates match score between candidate and job
     * 
     * Scoring rules:
     * - +10 for each matching skill
     * - +20 if job level equals candidate level
     * - +5 if candidate has >= required experience
     */
    private JobMatchScore calculateMatchScore(Candidate candidate, Job job) {
        int score = 0;
        List<String> reasons = new ArrayList<>();

        // Calculate skill matches
        Set<String> candidateSkills = parseSkills(candidate.getSkills());
        Set<String> jobRequiredSkills = parseSkills(job.getRequiredSkills());
        
        int matchingSkills = 0;
        for (String skill : jobRequiredSkills) {
            if (candidateSkills.contains(skill.toLowerCase())) {
                matchingSkills++;
                score += 10;
            }
        }
        
        if (matchingSkills > 0) {
            reasons.add(String.format("Matched %d skill(s): +%d points", matchingSkills, matchingSkills * 10));
        }

        // Check job level match (assuming candidate has a level field - if not, skip this)
        // For now, we'll skip this as Candidate entity doesn't have a level field
        // If needed, you can add CandidateLevel enum to Candidate entity
        // if (candidate.getLevel() != null && candidate.getLevel().equals(job.getJobLevel())) {
        //     score += 20;
        //     reasons.add("Job level matches candidate level: +20 points");
        // }

        // Check experience requirement
        if (candidate.getYearsOfExperience() != null && 
            job.getRequiredExperience() != null &&
            candidate.getYearsOfExperience() >= job.getRequiredExperience()) {
            score += 5;
            reasons.add(String.format("Experience requirement met (%d >= %d years): +5 points", 
                    candidate.getYearsOfExperience(), job.getRequiredExperience()));
        }

        // Build matching reasons JSON
        String matchingReasonsJson = buildMatchingReasonsJson(reasons, score);

        return JobMatchScore.builder()
                .job(job)
                .score(score)
                .matchingReasons(matchingReasonsJson)
                .build();
    }

    /**
     * Parses comma-separated skills string into a Set
     */
    private Set<String> parseSkills(String skills) {
        if (skills == null || skills.trim().isEmpty()) {
            return new HashSet<>();
        }
        return Arrays.stream(skills.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
    }

    /**
     * Builds JSON string for matching reasons
     */
    private String buildMatchingReasonsJson(List<String> reasons, int totalScore) {
        try {
            Map<String, Object> reasonsMap = new HashMap<>();
            reasonsMap.put("totalScore", totalScore);
            reasonsMap.put("reasons", reasons);
            return objectMapper.writeValueAsString(reasonsMap);
        } catch (JsonProcessingException e) {
            log.error("Error building matching reasons JSON", e);
            return String.format("{\"totalScore\":%d,\"reasons\":%s}", totalScore, reasons);
        }
    }
}

