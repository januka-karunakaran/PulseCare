package com.hospital.backend.controller.supplychain;

import com.hospital.backend.service.supplychain.SupplyChainProcurementReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/supply-chain/reports")
@RequiredArgsConstructor
public class SupplyChainProcurementReportController {

    private final SupplyChainProcurementReportService reportService;

    @GetMapping("/procurement")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'BILLING_STAFF')")
    public ResponseEntity<SupplyChainProcurementReportService.ProcurementPerformanceReport> procurementReport(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam(required = false) String supplierId) {
        return ResponseEntity.ok(reportService.buildReport(facilityId, supplierId));
    }
}
