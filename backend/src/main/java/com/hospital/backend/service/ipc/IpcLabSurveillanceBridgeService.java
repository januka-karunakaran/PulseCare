package com.hospital.backend.service.ipc;

import com.hospital.backend.model.ipc.IpcSurveillanceCase;
import java.time.Instant;
import org.springframework.stereotype.Service;

@Service
public class IpcLabSurveillanceBridgeService {

    public IpcSurveillanceCase queueFromLabResult(
            String patientId,
            String encounterId,
            String facilityId,
            String organismRef,
            boolean resultSignedAndReleased) {
        if (!resultSignedAndReleased) {
            throw new SecurityException("Preliminary or unsigned lab results cannot enter IPC surveillance");
        }
        return IpcSurveillanceCase.builder()
                .patientId(patientId)
                .encounterId(encounterId)
                .facilityId(facilityId)
                .organismRef(organismRef)
                .classification("SUSPECTED")
                .eventDateUtc(Instant.now())
                .build();
    }
}
