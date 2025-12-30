package com.recruit.matching.repository;

import com.recruit.matching.entity.Job;
import com.recruit.matching.entity.Job.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Repository for Job entity
 * Provides query methods for recent jobs (last 30 days)
 */
@Repository
public interface JobRepository extends JpaRepository<Job, UUID> {
    
    /**
     * Find all published jobs created in the last 30 days
     * Used by matching processor to filter jobs
     */
    @Query("SELECT j FROM Job j WHERE j.status = 'PUBLISHED' " +
           "AND j.createdAt >= :thirtyDaysAgo " +
           "ORDER BY j.createdAt DESC")
    List<Job> findRecentPublishedJobs(@Param("thirtyDaysAgo") OffsetDateTime thirtyDaysAgo);
    
    List<Job> findByStatus(JobStatus status);
}

