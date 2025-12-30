package com.recruit.matching.batch.job;

import com.recruit.matching.batch.processor.CandidateMatchingProcessor;
import com.recruit.matching.batch.reader.CandidateItemReader;
import com.recruit.matching.batch.writer.RecommendationItemWriter;
import com.recruit.matching.entity.Candidate;
import com.recruit.matching.entity.Recommendation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import jakarta.persistence.EntityManagerFactory;

/**
 * Spring Batch Job Configuration
 * 
 * Job: Candidate Matching Job
 * - Step 1: Read active candidates (JpaPagingItemReader)
 * - Step 2: Process matching for each candidate (find top 3 jobs)
 * - Step 3: Write recommendations (DB + Kafka + Elasticsearch)
 * 
 * Configuration:
 * - Chunk size: 20
 * - Fault tolerance: skip on exception
 * - Retry: DB connection retry via Resilience4j
 */
@Slf4j
@Configuration
@EnableBatchProcessing
public class CandidateMatchingJobConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final EntityManagerFactory entityManagerFactory;
    private final CandidateMatchingProcessor processor;
    private final RecommendationItemWriter writer;

    @Autowired
    public CandidateMatchingJobConfig(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            EntityManagerFactory entityManagerFactory,
            CandidateMatchingProcessor processor,
            RecommendationItemWriter writer) {
        this.jobRepository = jobRepository;
        this.transactionManager = transactionManager;
        this.entityManagerFactory = entityManagerFactory;
        this.processor = processor;
        this.writer = writer;
    }

    /**
     * Defines the candidate matching job
     */
    @Bean
    public Job candidateMatchingJob() {
        return new JobBuilder("candidateMatchingJob", jobRepository)
                .start(candidateMatchingStep())
                .build();
    }

    /**
     * Defines the step that processes candidates and generates recommendations
     * 
     * Chunk size: 20 candidates per chunk
     * Fault tolerance: Skip exceptions, retry on transient failures
     */
    @Bean
    public Step candidateMatchingStep() {
        return new StepBuilder("candidateMatchingStep", jobRepository)
                .<Candidate, List<Recommendation>>chunk(20, transactionManager)
                .reader(candidateReader())
                .processor(processor)
                .writer(writer)
                .faultTolerant()
                .skip(Exception.class) // Skip on any exception to continue processing
                .skipLimit(100) // Allow up to 100 skips before job fails
                .retry(Exception.class) // Retry on exceptions (DB connection issues)
                .retryLimit(3) // Retry up to 3 times
                .build();
    }

    /**
     * Creates the candidate reader bean
     */
    @Bean
    public ItemReader<Candidate> candidateReader() {
        CandidateItemReader readerConfig = new CandidateItemReader();
        return readerConfig.candidateReader(entityManagerFactory);
    }
}

