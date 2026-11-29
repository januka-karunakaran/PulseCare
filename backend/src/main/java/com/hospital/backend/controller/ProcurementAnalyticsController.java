package com.hospital.backend.controller;

import com.hospital.backend.dto.common.ApiResponse;
import com.hospital.backend.dto.procurement.BatchValuationDTO;
import com.hospital.backend.dto.procurement.InventoryValuationSummaryDTO;
import com.hospital.backend.dto.procurement.SupplierPerformanceMetricsDTO;
import com.hospital.backend.service.ProcurementAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/procurement/analytics")
@RequiredArgsConstructor
public class ProcurementAnalyticsController {

    private final ProcurementAnalyticsService analyticsService;

    @GetMapping("/valuation/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'PROCUREMENT_OFFICER', 'HOSPITAL_ADMIN')")
    public ResponseEntity<ApiResponse<InventoryValuationSummaryDTO>> getValuationSummary() {
        InventoryValuationSummaryDTO summary = analyticsService.getInventoryValuationSummary();
        return ResponseEntity.ok(ApiResponse.success("Inventory valuation summary retrieved", summary));
    }

    @GetMapping("/valuation/batches")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'PROCUREMENT_OFFICER', 'HOSPITAL_ADMIN')")
    public ResponseEntity<ApiResponse<List<BatchValuationDTO>>> getBatchesValuation() {
        List<BatchValuationDTO> batches = analyticsService.getBatchesValuation();
        return ResponseEntity.ok(ApiResponse.success("Batches valuation retrieved", batches));
    }

    @GetMapping("/valuation/near-expiry")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'PROCUREMENT_OFFICER', 'HOSPITAL_ADMIN')")
    public ResponseEntity<ApiResponse<List<BatchValuationDTO>>> getNearExpiryBatches(
            @RequestParam(defaultValue = "90") int thresholdDays) {
        List<BatchValuationDTO> nearExpiry = analyticsService.getNearExpiryBatches(thresholdDays);
        return ResponseEntity.ok(ApiResponse.success("Near expiry batches retrieved", nearExpiry));
    }

    @GetMapping("/suppliers/performance")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'PROCUREMENT_OFFICER', 'HOSPITAL_ADMIN')")
    public ResponseEntity<ApiResponse<List<SupplierPerformanceMetricsDTO>>> getSupplierPerformance() {
        List<SupplierPerformanceMetricsDTO> metrics = analyticsService.getSupplierPerformanceMetrics();
        return ResponseEntity.ok(ApiResponse.success("Supplier performance metrics retrieved", metrics));
    }

    @GetMapping("/valuation/export-csv")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'PROCUREMENT_OFFICER', 'HOSPITAL_ADMIN')")
    public ResponseEntity<byte[]> exportValuationCsv() {
        byte[] csvData = analyticsService.exportValuationCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"inventory_valuation.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvData);
    }
}
