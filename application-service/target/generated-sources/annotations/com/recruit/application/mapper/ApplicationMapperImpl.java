package com.recruit.application.mapper;

import com.recruit.application.dto.ApplicationDTO;
import com.recruit.application.entity.Application;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-12-03T09:12:00+0700",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.44.0.v20251118-1623, environment: Java 21.0.9 (Eclipse Adoptium)"
)
@Component
public class ApplicationMapperImpl implements ApplicationMapper {

    @Override
    public ApplicationDTO toDto(Application e) {
        if ( e == null ) {
            return null;
        }

        ApplicationDTO.ApplicationDTOBuilder applicationDTO = ApplicationDTO.builder();

        applicationDTO.appliedAt( e.getAppliedAt() );
        applicationDTO.candidateId( e.getCandidateId() );
        applicationDTO.coverLetter( e.getCoverLetter() );
        applicationDTO.id( e.getId() );
        applicationDTO.jobId( e.getJobId() );
        applicationDTO.notes( e.getNotes() );
        applicationDTO.status( e.getStatus() );
        applicationDTO.updatedAt( e.getUpdatedAt() );
        applicationDTO.viewedAt( e.getViewedAt() );

        return applicationDTO.build();
    }

    @Override
    public Application toEntity(ApplicationDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Application.ApplicationBuilder application = Application.builder();

        application.appliedAt( dto.getAppliedAt() );
        application.candidateId( dto.getCandidateId() );
        application.coverLetter( dto.getCoverLetter() );
        application.id( dto.getId() );
        application.jobId( dto.getJobId() );
        application.notes( dto.getNotes() );
        application.status( dto.getStatus() );
        application.updatedAt( dto.getUpdatedAt() );
        application.viewedAt( dto.getViewedAt() );

        return application.build();
    }
}
