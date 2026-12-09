package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.hospital.backend.service.portal.TeleconsultationEhrBridgeService;
import com.hospital.backend.service.portal.TelehealthClinicianService;
import java.util.Map;
import org.junit.jupiter.api.Test;

class TeleconsultationEhrBridgeServiceTest {

    @Test
    void linksToAuthoritativeEhrWithoutAutoCompletion() {
        TelehealthClinicianService clinicianService = mock(TelehealthClinicianService.class);
        TeleconsultationEhrBridgeService service = new TeleconsultationEhrBridgeService(clinicianService);

        Map<String, Object> link = service.buildAuthoritativeEncounterLink("doc-1", "apt-1", "enc-1");
        verify(clinicianService).requireVerifiedClinician("doc-1");
        assertEquals("/api/ehr/notes", link.get("authoritativeEhrEndpoint"));
        assertEquals(false, link.get("autoCompleted"));
    }
}
