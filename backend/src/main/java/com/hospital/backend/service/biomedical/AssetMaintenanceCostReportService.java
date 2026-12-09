package com.hospital.backend.service.biomedical;

import java.math.BigDecimal;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class AssetMaintenanceCostReportService {

    public Map<String, Object> summarizeMaintenanceCost(BigDecimal partsCostLkr, BigDecimal laborCostLkr, boolean accountingMapped) {
        BigDecimal total = (partsCostLkr == null ? BigDecimal.ZERO : partsCostLkr)
                .add(laborCostLkr == null ? BigDecimal.ZERO : laborCostLkr);
        return Map.of(
                "currency", "LKR",
                "totalMaintenanceCostLkr", total,
                "accountingMappingStatus", accountingMapped ? "MAPPED" : "UNCONFIGURED_MAPPING"
        );
    }
}
