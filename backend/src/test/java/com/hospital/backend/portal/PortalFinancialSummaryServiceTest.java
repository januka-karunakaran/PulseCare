package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import com.hospital.backend.service.portal.PatientPortalLinkingService;
import com.hospital.backend.service.portal.PortalFinancialSummaryService;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PortalFinancialSummaryServiceTest {

    @Test
    void computesLkrBalanceWithBigDecimalAndNotConfiguredGateway() {
        PatientPortalLinkingService linkingService = mock(PatientPortalLinkingService.class);
        PortalFinancialSummaryService service = new PortalFinancialSummaryService(linkingService);

        Map<String, Object> summary = service.buildFinancialSummary(
                "user-1", "pat-1", "fac-1", new BigDecimal("15000.00"), new BigDecimal("5000.00"));
        assertEquals("LKR", summary.get("currency"));
        assertEquals(new BigDecimal("10000.00"), summary.get("outstandingBalance"));
        assertEquals("NOT_CONFIGURED", summary.get("paymentGatewayStatus"));
    }
}
