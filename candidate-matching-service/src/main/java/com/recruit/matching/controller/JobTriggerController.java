package com.recruit.matching.controller;

import com.recruit.matching.service.JobTriggerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.JobExecution;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST Controller to trigger the candidate matching batch job
 * Provides endpoints to start, stop, and check job status
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
public class JobTriggerController {

    private final JobTriggerService jobTriggerService;

    /**
     * Triggers the candidate matching job
     * 
     * @return Job execution details
     */
    @PostMapping("/candidate-matching/trigger")
    public ResponseEntity<Map<String, Object>> triggerMatchingJob() {
        log.info("Triggering candidate matching job");
        try {
            JobExecution jobExecution = jobTriggerService.triggerCandidateMatchingJob();
            return ResponseEntity.ok(Map.of(
                    "jobId", jobExecution.getJobId(),
                    "executionId", jobExecution.getId(),
                    "status", jobExecution.getStatus().toString(),
                    "startTime", jobExecution.getStartTime() != null ? jobExecution.getStartTime().toString() : "N/A"
            ));
        } catch (Exception e) {
            log.error("Failed to trigger candidate matching job", e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to trigger job: " + e.getMessage()));
        }
    }

    /**
     * Gets the status of the last job execution
     * 
     * @return Job execution status
     */
    @GetMapping("/candidate-matching/status")
    public ResponseEntity<Map<String, Object>> getJobStatus() {
        try {
            JobExecution jobExecution = jobTriggerService.getLastJobExecution();
            if (jobExecution == null) {
                return ResponseEntity.ok(Map.of("status", "NO_JOB_FOUND"));
            }
            return ResponseEntity.ok(Map.of(
                    "jobId", jobExecution.getJobId(),
                    "executionId", jobExecution.getId(),
                    "status", jobExecution.getStatus().toString(),
                    "startTime", jobExecution.getStartTime() != null ? jobExecution.getStartTime().toString() : "N/A",
                    "endTime", jobExecution.getEndTime() != null ? jobExecution.getEndTime().toString() : "N/A"
            ));
        } catch (Exception e) {
            log.error("Failed to get job status", e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to get job status: " + e.getMessage()));
        }
    }
}

