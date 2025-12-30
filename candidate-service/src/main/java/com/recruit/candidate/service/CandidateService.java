package com.recruit.candidate.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recruit.candidate.dto.CandidateDTO;
import com.recruit.candidate.entity.Candidate;
import com.recruit.candidate.mapper.CandidateMapper;
import com.recruit.candidate.repository.CandidateRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CandidateService {
    private final CandidateRepository repo;
    private final CandidateMapper mapper;

    public CandidateService(CandidateRepository repo, CandidateMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Transactional
    public CandidateDTO create(CandidateDTO dto) {
        Candidate entity = mapper.toEntity(dto);
        entity.setId(UUID.randomUUID());
        entity.setCreatedAt(OffsetDateTime.now());
        Candidate saved = repo.save(entity);
        return mapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public CandidateDTO getById(UUID id) {
        return repo.findById(id).map(mapper::toDto).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<CandidateDTO> searchByName(String q) {
        return repo.findByNameContainingIgnoreCase(q).stream().map(mapper::toDto).collect(Collectors.toList());
    }
}
