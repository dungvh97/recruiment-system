package com.recruit.candidate.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.recruit.candidate.dto.CandidateDTO;
import com.recruit.candidate.service.CandidateService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/candidates")
public class CandidateController {
    private final CandidateService service;

    public CandidateController(CandidateService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CandidateDTO> create(@Valid @RequestBody CandidateDTO dto) {
        CandidateDTO created = service.create(dto);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CandidateDTO> getById(@PathVariable UUID id) {
        CandidateDTO dto = service.getById(id);
        if (dto == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    public ResponseEntity<List<CandidateDTO>> search(@RequestParam(name = "q", defaultValue = "") String q) {
        if (q.isBlank()) return ResponseEntity.ok(List.of());
        return ResponseEntity.ok(service.searchByName(q));
    }
}
