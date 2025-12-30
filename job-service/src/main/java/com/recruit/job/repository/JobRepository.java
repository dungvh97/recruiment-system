package com.recruit.job.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recruit.job.entity.Job;
import com.recruit.job.entity.Job.JobStatus;

import java.util.List;
import java.util.UUID;

public interface JobRepository extends JpaRepository<Job, UUID> {
    List<Job> findByCompanyId(String companyId);
    List<Job> findByStatus(JobStatus status);
    List<Job> findByTitleContainingIgnoreCase(String title);
    List<Job> findByLocationContainingIgnoreCase(String location);
    List<Job> findByCompanyIdAndStatus(String companyId, JobStatus status);
}

