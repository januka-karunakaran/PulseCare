package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import com.hospital.backend.service.portal.PatientPortalLinkingService;
import com.hospital.backend.service.portal.PortalAppointmentAvailabilityService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PortalAppointmentAvailabilityServiceTest {

    @Test
    void filtersToOpenAuthoritativeSlotsWithColomboTimezone() {
        PatientPortalLinkingService linkingService = mock(PatientPortalLinkingService.class);
        PortalAppointmentAvailabilityService service = new PortalAppointmentAvailabilityService(linkingService);

        List<Map<String, String>> slots = List.of(
                Map.of("slotId", "s1", "status", "OPEN"),
                Map.of("slotId", "s2", "status", "BOOKED")
        );
        Map<String, Object> result = service.listAvailableSlots("user-1", "pat-1", "fac-1", slots);
        assertEquals("Asia/Colombo", result.get("timezone"));
        assertEquals(1, ((List<?>) result.get("slots")).size());
    }
}
