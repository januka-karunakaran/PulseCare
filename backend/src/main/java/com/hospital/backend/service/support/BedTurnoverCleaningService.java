package com.hospital.backend.service.support;

import com.hospital.backend.model.support.HousekeepingTask;
import org.springframework.stereotype.Service;

@Service
public class BedTurnoverCleaningService {

    public void assertBedReadyForAdmission(HousekeepingTask terminalCleaningTask) {
        if (terminalCleaningTask == null || !"SUPERVISOR_VERIFIED".equals(terminalCleaningTask.getStatus())) {
            throw new IllegalStateException("Bed cannot be marked ready before SUPERVISOR_VERIFIED terminal cleaning");
        }
    }
}
