package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import com.hospital.backend.service.ehr.FailClosedBinaryStorageAdapter;
import com.hospital.backend.service.portal.PatientPortalLinkingService;
import com.hospital.backend.service.portal.PortalMessageAttachmentService;
import org.junit.jupiter.api.Test;

class PortalMessageAttachmentServiceTest {

    @Test
    void failsClosedWhenBinaryStorageNotConfigured() {
        PatientPortalLinkingService linkingService = mock(PatientPortalLinkingService.class);
        PortalMessageAttachmentService service = new PortalMessageAttachmentService(
                linkingService, new FailClosedBinaryStorageAdapter());

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> service.attachFile("user-1", "pat-1", "fac-1", "thr-1", "obj-1", new byte[] {1, 2}));
        assertTrue(ex.getMessage().contains("NOT_CONFIGURED"));
    }
}
