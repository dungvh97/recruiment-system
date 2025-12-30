package com.recruit.job.dto;

import com.recruit.job.entity.Job;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobDTO {
    private UUID id;
    
    @NotBlank(message = "Title is required")
    private String title;
    
    @NotBlank(message = "Company ID is required")
    private String companyId;
    
    private String description;
    
    @NotBlank(message = "Location is required")
    private String location;
    
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    
    @NotNull(message = "Status is required")
    private Job.JobStatus status;
    
    private String imageUrl;
    
    private Integer vacancyCount;
    
    private Integer appliedCount;
    
    private OffsetDateTime createdAt;
    
    private OffsetDateTime updatedAt;
    
    private OffsetDateTime closedAt;
}

