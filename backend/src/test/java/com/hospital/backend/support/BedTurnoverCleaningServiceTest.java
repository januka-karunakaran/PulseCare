package com.hospital.backend.support;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.hospital.backend.model.support.HousekeepingTask;
import com.hospital.backend.service.support.BedTurnoverCleaningService;
import org.junit.jupiter.api.Test;

class BedTurnoverCleaningServiceTest {

    @Test
    void blocksBedReadinessBeforeSupervisorVerification() {
        BedTurnoverCleaningService service = new BedTurnoverCleaningService();
        HousekeepingTask unverified = HousekeepingTask.builder().status("ASSIGNED").build();
        assertThrows(IllegalStateException.class, () -> service.assertBedReadyForAdmission(unverified));

        unverified.setStatus("SUPERVISOR_VERIFIED");
        assertDoesNotThrow(() -> service.assertBedReadyForAdmission(unverified));
    }
}
