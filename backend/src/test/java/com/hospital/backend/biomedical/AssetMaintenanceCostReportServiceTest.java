package com.hospital.backend.biomedical;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.hospital.backend.service.biomedical.AssetMaintenanceCostReportService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class AssetMaintenanceCostReportServiceTest {

    @Test
    void computesBigDecimalCostAndLabelsUnconfiguredMapping() {
        AssetMaintenanceCostReportService service = new AssetMaintenanceCostReportService();
        var res = service.summarizeMaintenanceCost(new BigDecimal("1200.00"), new BigDecimal("800.00"), false);
        assertEquals(new BigDecimal("2000.00"), res.get("totalMaintenanceCostLkr"));
        assertEquals("UNCONFIGURED_MAPPING", res.get("accountingMappingStatus"));
    }
}
