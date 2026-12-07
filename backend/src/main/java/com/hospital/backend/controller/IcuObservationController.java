package com.hospital.backend.controller;

import com.hospital.backend.model.IcuObservation;
import com.hospital.backend.service.IcuObservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/icu/observations")
@RequiredArgsConstructor
public class IcuObservationController {

    private final IcuObservationService observationService;

    @PostMapping("/{encounterId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<IcuObservation> record(
            @PathVariable String encounterId,
            @RequestParam String patientId,
            @RequestParam String metricCode,
            @RequestParam String value,
            @RequestParam String unit,
            @RequestParam(required = false) Instant collectedAt,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(observationService.recordObservation(encounterId, patientId, metricCode, value, unit, collectedAt, actor));
    }

    @GetMapping("/{encounterId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<List<IcuObservation>> getFlowsheet(@PathVariable String encounterId) {
        return ResponseEntity.ok(observationService.getFlowsheet(encounterId));
    }
}
