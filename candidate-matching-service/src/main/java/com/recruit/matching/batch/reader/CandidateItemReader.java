package com.recruit.matching.batch.reader;

import com.recruit.matching.entity.Candidate;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.batch.item.database.JpaPagingItemReader;
import org.springframework.batch.item.database.builder.JpaPagingItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * Spring Batch ItemReader for reading active candidates
 * Uses JpaPagingItemReader to read candidates in chunks
 */
@Configuration
public class CandidateItemReader {

    /**
     * Creates a JpaPagingItemReader that reads active candidates
     * Query: SELECT * FROM CANDIDATES WHERE STATUS = 'ACTIVE'
     * 
     * @param entityManagerFactory JPA EntityManagerFactory
     * @return JpaPagingItemReader configured to read active candidates
     */
    @Bean
    public JpaPagingItemReader<Candidate> candidateReader(EntityManagerFactory entityManagerFactory) {
        Map<String, Object> parameterValues = new HashMap<>();
        parameterValues.put("status", Candidate.CandidateStatus.ACTIVE);

        return new JpaPagingItemReaderBuilder<Candidate>()
                .name("candidateReader")
                .entityManagerFactory(entityManagerFactory)
                .queryString("SELECT c FROM Candidate c WHERE c.status = :status")
                .parameterValues(parameterValues)
                .pageSize(20) // chunk size
                .build();
    }
}

