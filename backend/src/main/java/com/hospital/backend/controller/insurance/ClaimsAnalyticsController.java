package com.hospital.backend.controller.insurance;

import com.hospital.backend.dto.insurance.ClaimsAnalyticsSummaryDTO;
import com.hospital.backend.service.insurance.ClaimsAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/insurance/analytics")
@RequiredArgsConstructor
public class ClaimsAnalyticsController {
    private final ClaimsAnalyticsService analyticsService;

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCE_OFFICER','INSURANCE_DESK')")
    public ResponseEntity<ClaimsAnalyticsSummaryDTO> getSummary() {
        return ResponseEntity.ok(analyticsService.getSummary());
    }
}
