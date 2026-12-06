package com.hospital.backend.controller;

import com.hospital.backend.dto.ed.EdAnalyticsSummaryDTO;
import com.hospital.backend.service.EdAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ed/analytics")
@RequiredArgsConstructor
public class EdAnalyticsController {

    private final EdAnalyticsService analyticsService;

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'FINANCE')")
    public ResponseEntity<EdAnalyticsSummaryDTO> getSummary() {
        return ResponseEntity.ok(analyticsService.getSummary());
    }
}
