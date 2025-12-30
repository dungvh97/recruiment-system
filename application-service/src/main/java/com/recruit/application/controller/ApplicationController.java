package com.recruit.application.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.recruit.application.dto.ApplicationDTO;
import com.recruit.application.entity.Application;
import com.recruit.application.service.ApplicationService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {
    private final ApplicationService service;

    public ApplicationController(ApplicationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApplicationDTO> create(@Valid @RequestBody ApplicationDTO dto) {
        ApplicationDTO created = service.create(dto);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApplicationDTO> getById(@PathVariable UUID id) {
        ApplicationDTO dto = service.getById(id);
        if (dto == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    public ResponseEntity<List<ApplicationDTO>> getAll(
            @RequestParam(required = false) UUID jobId,
            @RequestParam(required = false) UUID candidateId,
            @RequestParam(required = false) String status) {
        List<ApplicationDTO> results;
        if (jobId != null) {
            results = service.getByJobId(jobId);
        } else if (candidateId != null) {
            results = service.getByCandidateId(candidateId);
        } else if (status != null && !status.isBlank()) {
            try {
                Application.ApplicationStatus statusEnum = Application.ApplicationStatus.valueOf(status.toUpperCase());
                results = service.getByStatus(statusEnum);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().build();
            }
        } else {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(results);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApplicationDTO> update(@PathVariable UUID id, @Valid @RequestBody ApplicationDTO dto) {
        ApplicationDTO updated = service.update(id, dto);
        return ResponseEntity.ok(updated);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApplicationDTO> updateStatus(
            @PathVariable UUID id,
            @RequestParam String status) {
        try {
            Application.ApplicationStatus statusEnum = Application.ApplicationStatus.valueOf(status.toUpperCase());
            ApplicationDTO updated = service.updateStatus(id, statusEnum);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/withdraw")
    public ResponseEntity<Void> withdraw(@PathVariable UUID id) {
        service.withdraw(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

