package com.hospital.backend.controller.supplychain;

import com.hospital.backend.service.supplychain.SupplyChainAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/supply-chain/analytics")
@RequiredArgsConstructor
public class SupplyChainAnalyticsController {

    private final SupplyChainAnalyticsService analyticsService;

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH', 'BILLING_STAFF')")
    public ResponseEntity<SupplyChainAnalyticsService.SupplyChainDashboardSummary> summary(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId) {
        return ResponseEntity.ok(analyticsService.getDashboardSummary(facilityId));
    }
}
