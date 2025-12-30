package com.recruit.matching.repository;

import com.recruit.matching.entity.Candidate;
import com.recruit.matching.entity.Candidate.CandidateStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for Candidate entity
 * Provides query methods for active candidates
 */
@Repository
public interface CandidateRepository extends JpaRepository<Candidate, UUID> {
    
    /**
     * Find all active candidates
     * Used by Spring Batch reader
     */
    @Query("SELECT c FROM Candidate c WHERE c.status = 'ACTIVE'")
    List<Candidate> findActiveCandidates();
    
    List<Candidate> findByStatus(CandidateStatus status);
}

