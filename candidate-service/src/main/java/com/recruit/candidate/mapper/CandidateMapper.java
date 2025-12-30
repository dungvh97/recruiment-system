package com.recruit.candidate.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import com.recruit.candidate.dto.CandidateDTO;
import com.recruit.candidate.entity.Candidate;

@Mapper(componentModel = "spring")
public interface CandidateMapper {
    CandidateMapper INSTANCE = Mappers.getMapper(CandidateMapper.class);

    CandidateDTO toDto(Candidate e);
    Candidate toEntity(CandidateDTO dto);
}
