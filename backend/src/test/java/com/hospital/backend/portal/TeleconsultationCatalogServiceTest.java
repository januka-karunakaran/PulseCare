package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hospital.backend.model.portal.TeleconsultationServiceCatalogItem;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class TeleconsultationCatalogServiceTest {

    @Test
    void catalogItemIncludesEmergencyDisclaimer() {
        TeleconsultationServiceCatalogItem item = TeleconsultationServiceCatalogItem.builder()
                .serviceCode("TELE-GP-01")
                .specialty("General Practice")
                .feeLkr(new BigDecimal("2500.00"))
                .build();
        assertTrue(item.getEmergencyDisclaimer().contains("NOT for emergencies"));
    }
}
