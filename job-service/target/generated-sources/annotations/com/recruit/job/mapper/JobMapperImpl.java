package com.recruit.job.mapper;

import com.recruit.job.dto.JobDTO;
import com.recruit.job.entity.Job;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-12-03T09:12:05+0700",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.44.0.v20251118-1623, environment: Java 21.0.9 (Eclipse Adoptium)"
)
@Component
public class JobMapperImpl implements JobMapper {

    @Override
    public JobDTO toDto(Job e) {
        if ( e == null ) {
            return null;
        }

        JobDTO.JobDTOBuilder jobDTO = JobDTO.builder();

        jobDTO.appliedCount( e.getAppliedCount() );
        jobDTO.closedAt( e.getClosedAt() );
        jobDTO.companyId( e.getCompanyId() );
        jobDTO.createdAt( e.getCreatedAt() );
        jobDTO.description( e.getDescription() );
        jobDTO.id( e.getId() );
        jobDTO.imageUrl( e.getImageUrl() );
        jobDTO.location( e.getLocation() );
        jobDTO.salaryMax( e.getSalaryMax() );
        jobDTO.salaryMin( e.getSalaryMin() );
        jobDTO.status( e.getStatus() );
        jobDTO.title( e.getTitle() );
        jobDTO.updatedAt( e.getUpdatedAt() );
        jobDTO.vacancyCount( e.getVacancyCount() );

        return jobDTO.build();
    }

    @Override
    public Job toEntity(JobDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Job.JobBuilder job = Job.builder();

        job.appliedCount( dto.getAppliedCount() );
        job.closedAt( dto.getClosedAt() );
        job.companyId( dto.getCompanyId() );
        job.createdAt( dto.getCreatedAt() );
        job.description( dto.getDescription() );
        job.id( dto.getId() );
        job.imageUrl( dto.getImageUrl() );
        job.location( dto.getLocation() );
        job.salaryMax( dto.getSalaryMax() );
        job.salaryMin( dto.getSalaryMin() );
        job.status( dto.getStatus() );
        job.title( dto.getTitle() );
        job.updatedAt( dto.getUpdatedAt() );
        job.vacancyCount( dto.getVacancyCount() );

        return job.build();
    }
}
