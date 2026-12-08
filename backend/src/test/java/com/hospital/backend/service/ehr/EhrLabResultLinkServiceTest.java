package com.hospital.backend.service.ehr;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EhrLabResultLinkServiceTest {
    private final EhrLabResultLinkService service = new EhrLabResultLinkService();

    @Test
    void blocksCrossPatientAndUnpublishedLabResults() {
        assertThrows(SecurityException.class,
            () -> service.filterReleasedForPatient("PAT-1", "PAT-2", false, List.of("RELEASED")));
        assertEquals(List.of("RELEASED"),
            service.filterReleasedForPatient("PAT-1", "PAT-1", false, List.of("DRAFT", "RELEASED")));
    }
}
