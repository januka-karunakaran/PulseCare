package com.hospital.backend.controller;

import com.hospital.backend.dto.or.OrAnalyticsSummaryDTO;
import com.hospital.backend.service.OrAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/or/analytics")
@RequiredArgsConstructor
public class OrAnalyticsController {

    private final OrAnalyticsService analyticsService;

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'FINANCE')")
    public ResponseEntity<OrAnalyticsSummaryDTO> getSummary() {
        return ResponseEntity.ok(analyticsService.getSummary());
    }
}
