package com.hospital.backend.phase14;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.hospital.backend.service.biomedical.AssetMaintenanceCostReportService;
import com.hospital.backend.service.ipc.IpcHandHygieneComplianceService;
import com.hospital.backend.service.quality.QualityIndicatorsService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class Phase14CrossModuleRegressionTest {

    @Test
    void verifiesCrossDomainIndicatorsAndCostReporting() {
        IpcHandHygieneComplianceService ipc = new IpcHandHygieneComplianceService();
        assertEquals("INSUFFICIENT_DATA", ipc.calculateCompliance(0, 0).get("status"));

        QualityIndicatorsService quality = new QualityIndicatorsService();
        assertEquals(false, quality.buildGovernanceSummary(2, 0, true).get("accreditationComplianceClaimed"));

        AssetMaintenanceCostReportService bio = new AssetMaintenanceCostReportService();
        assertEquals(new BigDecimal("1500.00"),
                bio.summarizeMaintenanceCost(new BigDecimal("1000.00"), new BigDecimal("500.00"), false)
                        .get("totalMaintenanceCostLkr"));
    }
}
