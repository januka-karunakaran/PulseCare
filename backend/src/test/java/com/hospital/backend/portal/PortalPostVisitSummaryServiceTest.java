package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import com.hospital.backend.service.portal.PatientPortalLinkingService;
import com.hospital.backend.service.portal.PortalPostVisitSummaryService;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PortalPostVisitSummaryServiceTest {

    @Test
    void blocksUnsignedPostVisitSummary() {
        PatientPortalLinkingService linkingService = mock(PatientPortalLinkingService.class);
        PortalPostVisitSummaryService service = new PortalPostVisitSummaryService(linkingService);

        assertThrows(SecurityException.class,
                () -> service.getReleasedPostVisitSummary("user-1", "pat-1", "fac-1", "enc-1", false, "Rest"));

        Map<String, Object> res = service.getReleasedPostVisitSummary(
                "user-1", "pat-1", "fac-1", "enc-1", true, "Follow up in 2 weeks");
        assertEquals(true, res.get("clinicianSigned"));
        assertEquals(false, res.get("automatedRecommendations"));
    }
}
