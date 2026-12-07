package com.hospital.backend.controller;

import com.hospital.backend.dto.icu.IcuCensusSummaryDTO;
import com.hospital.backend.service.IcuAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/icu/analytics")
@RequiredArgsConstructor
public class IcuAnalyticsController {

    private final IcuAnalyticsService analyticsService;

    @GetMapping("/census")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'FINANCE')")
    public ResponseEntity<IcuCensusSummaryDTO> getCensus() {
        return ResponseEntity.ok(analyticsService.getCensusSummary());
    }
}
