package com.hospital.backend.controller;

import com.hospital.backend.model.AnesthesiaRecord;
import com.hospital.backend.service.AnesthesiaRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/or/anesthesia")
@RequiredArgsConstructor
public class AnesthesiaRecordController {

    private final AnesthesiaRecordService anesthesiaRecordService;

    @PostMapping("/{caseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<AnesthesiaRecord> recordManualEntry(
            @PathVariable String caseId,
            @RequestParam String techniqueCategory,
            @RequestParam(required = false) Instant startAt,
            @RequestParam(required = false) Instant endAt,
            @RequestParam(required = false) String notes,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(anesthesiaRecordService.recordManualEntry(caseId, techniqueCategory, startAt, endAt, notes, actor));
    }

    @GetMapping("/{caseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<List<AnesthesiaRecord>> getByCase(@PathVariable String caseId) {
        return ResponseEntity.ok(anesthesiaRecordService.getByCase(caseId));
    }
}
