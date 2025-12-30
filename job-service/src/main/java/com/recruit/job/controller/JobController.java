package com.recruit.job.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.recruit.job.dto.JobDTO;
import com.recruit.job.service.JobService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/jobs")
public class JobController {
    private final JobService service;

    public JobController(JobService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<JobDTO> create(@Valid @RequestBody JobDTO dto) {
        JobDTO created = service.create(dto);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobDTO> getById(@PathVariable UUID id) {
        JobDTO dto = service.getById(id);
        if (dto == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    public ResponseEntity<List<JobDTO>> getAll(
            @RequestParam(required = false) String companyId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String location) {
        List<JobDTO> results;
        if (companyId != null) {
            results = service.getByCompanyId(companyId);
        } else if (status != null && "PUBLISHED".equals(status)) {
            results = service.getPublishedJobs();
        } else if (title != null && !title.isBlank()) {
            results = service.searchByTitle(title);
        } else if (location != null && !location.isBlank()) {
            results = service.searchByLocation(location);
        } else {
            results = service.getAll();
        }
        return ResponseEntity.ok(results);
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobDTO> update(@PathVariable UUID id, @Valid @RequestBody JobDTO dto) {
        JobDTO updated = service.update(id, dto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

