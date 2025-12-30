package com.recruit.matching.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobInstance;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for triggering and managing batch jobs
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JobTriggerService {

    private final JobLauncher jobLauncher;
    private final Job candidateMatchingJob;
    private final JobExplorer jobExplorer;

    /**
     * Triggers the candidate matching job
     * 
     * @return JobExecution with execution details
     */
    public JobExecution triggerCandidateMatchingJob() throws Exception {
        log.info("Starting candidate matching job");

        // Create unique job parameters to allow multiple runs
        JobParameters jobParameters = new JobParametersBuilder()
                .addString("timestamp", LocalDateTime.now().toString())
                .addLong("time", System.currentTimeMillis())
                .toJobParameters();

        // Launch the job
        JobExecution jobExecution = jobLauncher.run(candidateMatchingJob, jobParameters);
        
        log.info("Job execution started with ID: {}", jobExecution.getId());
        return jobExecution;
    }

    /**
     * Gets the last job execution for the candidate matching job
     * 
     * @return Last JobExecution or null if none found
     */
    public JobExecution getLastJobExecution() {
        try {
            String jobName = candidateMatchingJob.getName();
            int jobInstanceCount = jobExplorer.getJobInstanceCount(jobName);
            
            if (jobInstanceCount == 0) {
                return null;
            }
            
            // Get the last job instance
            List<JobInstance> jobInstances = jobExplorer.getJobInstances(jobName, 0, 1);
            if (jobInstances.isEmpty()) {
                return null;
            }
            
            JobInstance lastInstance = jobInstances.get(0);
            List<JobExecution> executions = jobExplorer.getJobExecutions(lastInstance);
            
            return executions.isEmpty() ? null : executions.get(0);
        } catch (Exception e) {
            log.error("Failed to get last job execution", e);
            return null;
        }
    }
}

