package com.recruit.application.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recruit.application.entity.Application;
import com.recruit.application.entity.Application.ApplicationStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApplicationRepository extends JpaRepository<Application, UUID> {
    List<Application> findByJobId(UUID jobId);
    List<Application> findByCandidateId(UUID candidateId);
    List<Application> findByStatus(ApplicationStatus status);
    Optional<Application> findByJobIdAndCandidateId(UUID jobId, UUID candidateId);
    boolean existsByJobIdAndCandidateId(UUID jobId, UUID candidateId);
}

