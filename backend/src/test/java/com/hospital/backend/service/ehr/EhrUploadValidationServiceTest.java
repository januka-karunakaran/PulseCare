package com.hospital.backend.service.ehr;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class EhrUploadValidationServiceTest {
    private final EhrUploadValidationService service = new EhrUploadValidationService();

    @Test
    void rejectsPathTraversalDisallowedMimeAndMissingScanner() {
        assertThrows(IllegalStateException.class,
            () -> service.validateUpload("doc.pdf", "application/pdf", 1024, false));
        assertThrows(SecurityException.class,
            () -> service.validateUpload("../etc/passwd", "application/pdf", 1024, true));
        assertThrows(IllegalArgumentException.class,
            () -> service.validateUpload("evil.exe", "application/x-msdownload", 1024, true));
    }
}
