package com.recruit.application.dto;

import com.recruit.application.entity.Application;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationDTO {
    private UUID id;
    
    @NotNull(message = "Job ID is required")
    private UUID jobId;
    
    @NotNull(message = "Candidate ID is required")
    private UUID candidateId;
    
    @NotNull(message = "Status is required")
    private Application.ApplicationStatus status;
    
    private String coverLetter;
    
    private String notes;
    
    private OffsetDateTime appliedAt;
    
    private OffsetDateTime viewedAt;
    
    private OffsetDateTime updatedAt;
}

