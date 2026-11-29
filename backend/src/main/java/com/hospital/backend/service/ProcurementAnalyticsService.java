package com.hospital.backend.service;

import com.hospital.backend.dto.procurement.BatchValuationDTO;
import com.hospital.backend.dto.procurement.InventoryValuationSummaryDTO;
import com.hospital.backend.dto.procurement.SupplierPerformanceMetricsDTO;

import java.util.List;

public interface ProcurementAnalyticsService {
    InventoryValuationSummaryDTO getInventoryValuationSummary();
    List<BatchValuationDTO> getBatchesValuation();
    List<BatchValuationDTO> getNearExpiryBatches(int thresholdDays);
    List<SupplierPerformanceMetricsDTO> getSupplierPerformanceMetrics();
    byte[] exportValuationCsv();
}
