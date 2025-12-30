package com.recruit.matching.repository;

import com.recruit.matching.entity.Recommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Repository for Recommendation entity
 */
@Repository
public interface RecommendationRepository extends JpaRepository<Recommendation, UUID> {
    
    /**
     * Find all recommendations for a specific candidate
     */
    List<Recommendation> findByCandidateId(UUID candidateId);
    
    /**
     * Delete existing recommendations for a candidate before creating new ones
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM Recommendation r WHERE r.candidateId = :candidateId")
    void deleteByCandidateId(@Param("candidateId") UUID candidateId);
    
    /**
     * Find recommendations by job ID
     */
    List<Recommendation> findByJobId(UUID jobId);
}

