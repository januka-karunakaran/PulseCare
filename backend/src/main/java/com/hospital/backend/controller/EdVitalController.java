package com.hospital.backend.controller;

import com.hospital.backend.model.EdVitalObservation;
import com.hospital.backend.service.EdVitalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/ed/vitals")
@RequiredArgsConstructor
public class EdVitalController {

    private final EdVitalService vitalService;

    @PostMapping("/{visitId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<EdVitalObservation> record(
            @PathVariable String visitId,
            @RequestParam String vitalType,
            @RequestParam String value,
            @RequestParam String unit,
            @RequestParam(required = false) Instant recordedAt,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vitalService.recordManualVital(visitId, vitalType, value, unit, recordedAt, actor));
    }

    @GetMapping("/{visitId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<List<EdVitalObservation>> getVitals(@PathVariable String visitId) {
        return ResponseEntity.ok(vitalService.getVitals(visitId));
    }
}
