package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.hospital.backend.service.portal.PatientPortalLinkingService;
import com.hospital.backend.service.portal.PortalDashboardService;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PortalDashboardServiceTest {

    @Test
    void requiresVerifiedLinkAndReturnsTimezoneAndNotConfiguredNotices() {
        PatientPortalLinkingService linkingService = mock(PatientPortalLinkingService.class);
        PortalDashboardService service = new PortalDashboardService(linkingService);

        Map<String, Object> summary = service.getDashboardSummary("user-1", "pat-1", "fac-1");
        verify(linkingService).requireVerifiedAccess("user-1", "pat-1", "fac-1");
        assertEquals("Asia/Colombo", summary.get("timezone"));
        assertEquals("NOT_CONFIGURED", summary.get("videoProviderStatus"));
    }
}
