package com.hospital.backend.controller;

import com.hospital.backend.model.ReTriageEvent;
import com.hospital.backend.service.ReTriageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ed/retriage")
@RequiredArgsConstructor
public class ReTriageController {

    private final ReTriageService reTriageService;

    @PostMapping("/{visitId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<ReTriageEvent> recordReTriage(
            @PathVariable String visitId,
            @RequestParam String previousCategory,
            @RequestParam String newCategory,
            @RequestParam String reasonForChange,
            @RequestParam String policyVersion,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reTriageService.recordReTriage(visitId, previousCategory, newCategory, reasonForChange, policyVersion, actor));
    }

    @GetMapping("/{visitId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<List<ReTriageEvent>> getHistory(@PathVariable String visitId) {
        return ResponseEntity.ok(reTriageService.getHistory(visitId));
    }
}
