package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import com.hospital.backend.service.portal.PatientPortalLinkingService;
import com.hospital.backend.service.portal.PortalResultsReleaseService;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PortalResultsReleaseServiceTest {

    @Test
    void blocksUnreleasedResultsAndPreservesMetadataOnlyPacs() {
        PatientPortalLinkingService linkingService = mock(PatientPortalLinkingService.class);
        PortalResultsReleaseService service = new PortalResultsReleaseService(linkingService);

        assertThrows(SecurityException.class,
                () -> service.getReleasedResultMetadata("user-1", "pat-1", "fac-1", "res-1", false));

        Map<String, Object> meta = service.getReleasedResultMetadata("user-1", "pat-1", "fac-1", "res-1", true);
        assertEquals("METADATA_ONLY_NO_PACS", meta.get("pacsImagingMode"));
        assertEquals(false, meta.get("dicomRetrievalAllowed"));
    }
}
