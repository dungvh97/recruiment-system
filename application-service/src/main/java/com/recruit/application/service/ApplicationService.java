package com.recruit.application.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recruit.application.dto.ApplicationDTO;
import com.recruit.application.entity.Application;
import com.recruit.application.mapper.ApplicationMapper;
import com.recruit.application.repository.ApplicationRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ApplicationService {
    private final ApplicationRepository repo;
    private final ApplicationMapper mapper;

    public ApplicationService(ApplicationRepository repo, ApplicationMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Transactional
    public ApplicationDTO create(ApplicationDTO dto) {
        // Check if application already exists
        if (repo.existsByJobIdAndCandidateId(dto.getJobId(), dto.getCandidateId())) {
            throw new IllegalArgumentException("Application already exists for this job and candidate");
        }
        
        Application entity = mapper.toEntity(dto);
        entity.setId(UUID.randomUUID());
        entity.setStatus(Application.ApplicationStatus.APPLIED);
        entity.setAppliedAt(OffsetDateTime.now());
        entity.setUpdatedAt(OffsetDateTime.now());
        Application saved = repo.save(entity);
        return mapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public ApplicationDTO getById(UUID id) {
        return repo.findById(id).map(mapper::toDto).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<ApplicationDTO> getByJobId(UUID jobId) {
        return repo.findByJobId(jobId).stream().map(mapper::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ApplicationDTO> getByCandidateId(UUID candidateId) {
        return repo.findByCandidateId(candidateId).stream().map(mapper::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ApplicationDTO> getByStatus(Application.ApplicationStatus status) {
        return repo.findByStatus(status).stream().map(mapper::toDto).collect(Collectors.toList());
    }

    @Transactional
    public ApplicationDTO updateStatus(UUID id, Application.ApplicationStatus newStatus) {
        Application entity = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Application not found"));
        entity.setStatus(newStatus);
        entity.setUpdatedAt(OffsetDateTime.now());
        
        if (newStatus == Application.ApplicationStatus.VIEWED && entity.getViewedAt() == null) {
            entity.setViewedAt(OffsetDateTime.now());
        }
        
        Application saved = repo.save(entity);
        return mapper.toDto(saved);
    }

    @Transactional
    public ApplicationDTO update(UUID id, ApplicationDTO dto) {
        Application entity = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Application not found"));
        if (dto.getStatus() != null) {
            entity.setStatus(dto.getStatus());
            if (dto.getStatus() == Application.ApplicationStatus.VIEWED && entity.getViewedAt() == null) {
                entity.setViewedAt(OffsetDateTime.now());
            }
        }
        if (dto.getCoverLetter() != null) entity.setCoverLetter(dto.getCoverLetter());
        if (dto.getNotes() != null) entity.setNotes(dto.getNotes());
        entity.setUpdatedAt(OffsetDateTime.now());
        Application saved = repo.save(entity);
        return mapper.toDto(saved);
    }

    @Transactional
    public void withdraw(UUID id) {
        Application entity = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Application not found"));
        entity.setStatus(Application.ApplicationStatus.WITHDRAWN);
        entity.setUpdatedAt(OffsetDateTime.now());
        repo.save(entity);
    }

    @Transactional
    public void delete(UUID id) {
        repo.deleteById(id);
    }
}

