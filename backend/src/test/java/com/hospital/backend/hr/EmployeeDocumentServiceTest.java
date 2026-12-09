package com.hospital.backend.hr;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hospital.backend.service.ehr.FailClosedBinaryStorageAdapter;
import com.hospital.backend.service.hr.EmployeeDocumentService;
import org.junit.jupiter.api.Test;

class EmployeeDocumentServiceTest {

    @Test
    void failsClosedWhenBinaryStorageNotConfigured() {
        EmployeeDocumentService service = new EmployeeDocumentService(new FailClosedBinaryStorageAdapter());
        assertEquals("NOT_CONFIGURED", service.getStorageStatus());
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> service.storeConfidentialDocument("emp-1", "hr/doc-1.pdf", new byte[] {1, 2}));
        assertTrue(ex.getMessage().contains("NOT_CONFIGURED"));
    }
}
