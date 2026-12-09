package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import com.hospital.backend.service.portal.PatientPortalLinkingService;
import com.hospital.backend.service.portal.PortalEhrSummaryService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PortalEhrSummaryServiceTest {

    @Test
    void excludesDraftAndStaffOnlyRecords() {
        PatientPortalLinkingService linkingService = mock(PatientPortalLinkingService.class);
        PortalEhrSummaryService service = new PortalEhrSummaryService(linkingService);

        List<Map<String, String>> input = List.of(
                Map.of("id", "1", "status", "DRAFT", "releasedToPatient", "true"),
                Map.of("id", "2", "status", "SIGNED", "releasedToPatient", "true", "staffOnly", "true"),
                Map.of("id", "3", "status", "SIGNED", "releasedToPatient", "true")
        );

        List<Map<String, String>> visible = service.filterPatientVisibleRecords("user-1", "pat-1", "fac-1", input);
        assertEquals(1, visible.size());
        assertEquals("3", visible.get(0).get("id"));
    }
}
