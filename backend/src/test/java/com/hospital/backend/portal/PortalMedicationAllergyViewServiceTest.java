package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import com.hospital.backend.service.portal.PatientPortalLinkingService;
import com.hospital.backend.service.portal.PortalMedicationAllergyViewService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PortalMedicationAllergyViewServiceTest {

    @Test
    void returnsReadOnlyViewWithoutAutoRenewal() {
        PatientPortalLinkingService linkingService = mock(PatientPortalLinkingService.class);
        PortalMedicationAllergyViewService service = new PortalMedicationAllergyViewService(linkingService);

        Map<String, Object> view = service.getReadOnlyMedicationSummary(
                "user-1", "pat-1", "fac-1", List.of(), List.of());
        assertEquals(true, view.get("readOnly"));
        assertEquals(false, view.get("autoRenewalSupported"));
    }
}
