package com.recruit.job.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import com.recruit.job.dto.JobDTO;
import com.recruit.job.entity.Job;

@Mapper(componentModel = "spring")
public interface JobMapper {
    JobMapper INSTANCE = Mappers.getMapper(JobMapper.class);

    JobDTO toDto(Job e);
    Job toEntity(JobDTO dto);
}

