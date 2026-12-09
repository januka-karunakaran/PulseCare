package com.hospital.backend.ipc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.hospital.backend.service.ipc.IpcLabSurveillanceBridgeService;
import org.junit.jupiter.api.Test;

class IpcLabSurveillanceBridgeServiceTest {

    @Test
    void blocksUnsignedLabResultsAndQueuesAsSuspectedOnly() {
        IpcLabSurveillanceBridgeService service = new IpcLabSurveillanceBridgeService();
        assertThrows(SecurityException.class,
                () -> service.queueFromLabResult("pat-1", "enc-1", "fac-1", "MRSA", false));

        var queued = service.queueFromLabResult("pat-1", "enc-1", "fac-1", "MRSA", true);
        assertEquals("SUSPECTED", queued.getClassification());
    }
}
