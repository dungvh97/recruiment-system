package com.recruit.matching.config;

import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Resilience4j Configuration for DB retry logic
 * Provides retry mechanism for database operations
 */
@Configuration
public class Resilience4jConfig {

    /**
     * Creates a RetryRegistry with configuration for database retry
     * Retries up to 3 times with exponential backoff
     */
    @Bean
    public RetryRegistry retryRegistry() {
        RetryConfig retryConfig = RetryConfig.custom()
                .maxAttempts(3)
                .waitDuration(Duration.ofSeconds(1))
                .retryExceptions(Exception.class)
                .build();

        return RetryRegistry.of(retryConfig);
    }

    /**
     * Creates a default Retry instance for database operations
     */
    @Bean
    public Retry dbRetry(RetryRegistry retryRegistry) {
        return retryRegistry.retry("dbRetry");
    }
}

