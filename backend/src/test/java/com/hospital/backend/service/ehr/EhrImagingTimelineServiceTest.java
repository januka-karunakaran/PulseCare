package com.hospital.backend.service.ehr;

import com.hospital.backend.dto.ehr.EhrImagingTimelineDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EhrImagingTimelineServiceTest {
    private final EhrImagingTimelineService service = new EhrImagingTimelineService();

    @Test
    void preservesMetadataOnlyNoPacsMode() {
        EhrImagingTimelineDTO dto = service.projectStudy("ACC-1", "FINAL_SIGNED");
        assertEquals("METADATA_ONLY_NO_PACS", dto.viewerMode());
    }
}
