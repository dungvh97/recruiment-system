package com.recruit.candidate.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.recruit.candidate.entity.Candidate;

import java.util.List;
import java.util.UUID;

public interface CandidateRepository extends JpaRepository<Candidate, UUID> {
    List<Candidate> findByNameContainingIgnoreCase(String name);
    List<Candidate> findBySkillsContainingIgnoreCase(String skill);
}
