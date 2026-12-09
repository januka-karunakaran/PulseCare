package com.hospital.backend.biomedical;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.hospital.backend.service.biomedical.FacilitiesUtilityMonitoringService;
import org.junit.jupiter.api.Test;

class FacilitiesUtilityMonitoringServiceTest {

    @Test
    void marksUtilityReadingsAsManualNotLiveWithNotConfiguredIot() {
        FacilitiesUtilityMonitoringService service = new FacilitiesUtilityMonitoringService();
        var res = service.recordManualReading("MEDICAL_GAS", "4.2 BAR", "tech-1");
        assertEquals("MANUAL_NOT_LIVE", res.get("source"));
        assertEquals("NOT_CONFIGURED", res.get("iotTelemetryStatus"));
    }
}
