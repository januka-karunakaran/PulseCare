package com.hospital.backend.controller;

import com.hospital.backend.model.SurgicalCountRecord;
import com.hospital.backend.service.SurgicalCountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/or/counts")
@RequiredArgsConstructor
public class SurgicalCountController {

    private final SurgicalCountService countService;

    @PostMapping("/{caseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<SurgicalCountRecord> recordCount(
            @PathVariable String caseId,
            @RequestParam String phase,
            @RequestParam String category,
            @RequestParam int expected,
            @RequestParam int actual,
            @RequestParam String witnessId,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(countService.recordCount(caseId, phase, category, expected, actual, witnessId, actor));
    }

    @PostMapping("/{recordId}/resolve")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<SurgicalCountRecord> resolveDiscrepancy(
            @PathVariable String recordId,
            @RequestParam String resolutionNote,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.ok(countService.resolveDiscrepancy(recordId, resolutionNote, actor));
    }
}
