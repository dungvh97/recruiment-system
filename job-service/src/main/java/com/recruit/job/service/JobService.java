package com.recruit.job.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recruit.job.dto.JobDTO;
import com.recruit.job.entity.Job;
import com.recruit.job.mapper.JobMapper;
import com.recruit.job.repository.JobRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class JobService {
    private final JobRepository repo;
    private final JobMapper mapper;

    public JobService(JobRepository repo, JobMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Transactional
    public JobDTO create(JobDTO dto) {
        Job entity = mapper.toEntity(dto);
        entity.setId(UUID.randomUUID());
        entity.setCreatedAt(OffsetDateTime.now());
        entity.setUpdatedAt(OffsetDateTime.now());
        if (entity.getStatus() == null) {
            entity.setStatus(Job.JobStatus.DRAFT);
        }
        if (entity.getAppliedCount() == null) {
            entity.setAppliedCount(0);
        }
        Job saved = repo.save(entity);
        return mapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public JobDTO getById(UUID id) {
        return repo.findById(id).map(mapper::toDto).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<JobDTO> getAll() {
        return repo.findAll().stream().map(mapper::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<JobDTO> getByCompanyId(String companyId) {
        return repo.findByCompanyId(companyId).stream().map(mapper::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<JobDTO> getPublishedJobs() {
        return repo.findByStatus(Job.JobStatus.PUBLISHED).stream().map(mapper::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<JobDTO> searchByTitle(String title) {
        return repo.findByTitleContainingIgnoreCase(title).stream().map(mapper::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<JobDTO> searchByLocation(String location) {
        return repo.findByLocationContainingIgnoreCase(location).stream().map(mapper::toDto).collect(Collectors.toList());
    }

    @Transactional
    public JobDTO update(UUID id, JobDTO dto) {
        Job entity = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Job not found"));
        if (dto.getTitle() != null) entity.setTitle(dto.getTitle());
        if (dto.getDescription() != null) entity.setDescription(dto.getDescription());
        if (dto.getLocation() != null) entity.setLocation(dto.getLocation());
        if (dto.getSalaryMin() != null) entity.setSalaryMin(dto.getSalaryMin());
        if (dto.getSalaryMax() != null) entity.setSalaryMax(dto.getSalaryMax());
        if (dto.getStatus() != null) {
            entity.setStatus(dto.getStatus());
            if (dto.getStatus() == Job.JobStatus.CLOSED || dto.getStatus() == Job.JobStatus.CANCELLED) {
                entity.setClosedAt(OffsetDateTime.now());
            }
        }
        if (dto.getVacancyCount() != null) entity.setVacancyCount(dto.getVacancyCount());
        if (dto.getImageUrl() != null) entity.setImageUrl(dto.getImageUrl());
        entity.setUpdatedAt(OffsetDateTime.now());
        Job saved = repo.save(entity);
        return mapper.toDto(saved);
    }

    @Transactional
    public void delete(UUID id) {
        repo.deleteById(id);
    }

    @Transactional
    public JobDTO incrementAppliedCount(UUID id) {
        Job entity = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Job not found"));
        entity.setAppliedCount(entity.getAppliedCount() + 1);
        Job saved = repo.save(entity);
        return mapper.toDto(saved);
    }
}

