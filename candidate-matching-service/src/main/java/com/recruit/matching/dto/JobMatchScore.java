package com.recruit.matching.dto;

import com.recruit.matching.entity.Job;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO for job matching score calculation
 * Used in processor to hold job and its calculated match score
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobMatchScore {
    private Job job;
    private Integer score;
    private String matchingReasons; // JSON string explaining the match
}

