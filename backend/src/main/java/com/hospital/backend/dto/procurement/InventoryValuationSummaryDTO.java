package com.hospital.backend.dto.procurement;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryValuationSummaryDTO {
    private BigDecimal totalValuation;
    private long totalActiveBatches;
    private long nearExpiryBatchesCount;
    private BigDecimal nearExpiryValuation;
    private List<BatchValuationDTO> topValuedBatches;
    private Map<String, BigDecimal> valuationByMedicine;
}
