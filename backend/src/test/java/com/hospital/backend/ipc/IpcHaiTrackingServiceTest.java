package com.hospital.backend.ipc;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import com.hospital.backend.model.ipc.IpcHaiTrackingRecord;
import com.hospital.backend.repository.ipc.IpcHaiTrackingRecordRepository;
import com.hospital.backend.service.ipc.IpcHaiTrackingService;
import org.junit.jupiter.api.Test;

class IpcHaiTrackingServiceTest {

    @Test
    void requiresCaseDefinitionVersion() {
        IpcHaiTrackingService service = new IpcHaiTrackingService(mock(IpcHaiTrackingRecordRepository.class));
        IpcHaiTrackingRecord invalid = IpcHaiTrackingRecord.builder().haiCategory("CAUTI").build();
        assertThrows(IllegalArgumentException.class, () -> service.recordHai(invalid));
    }
}
