package com.hospital.backend.phase14;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.hospital.backend.model.support.HousekeepingTask;
import com.hospital.backend.service.ipc.IpcLabSurveillanceBridgeService;
import com.hospital.backend.service.support.BedTurnoverCleaningService;
import com.hospital.backend.service.support.DietaryMealOrderService;
import java.util.Set;
import org.junit.jupiter.api.Test;

class Phase14ClinicalSafetyStateMachineTest {

    @Test
    void enforcesSafetyCriticalStateTransitions() {
        IpcLabSurveillanceBridgeService labBridge = new IpcLabSurveillanceBridgeService();
        assertThrows(SecurityException.class,
                () -> labBridge.queueFromLabResult("pat-1", "enc-1", "fac-1", "MRSA", false));

        BedTurnoverCleaningService bedTurnover = new BedTurnoverCleaningService();
        assertThrows(IllegalStateException.class,
                () -> bedTurnover.assertBedReadyForAdmission(HousekeepingTask.builder().status("ASSIGNED").build()));

        DietaryMealOrderService dietary = new DietaryMealOrderService();
        assertThrows(IllegalStateException.class,
                () -> dietary.assertMealCompatible(Set.of("SHELLFISH"), Set.of("PRAWN_CURRY", "SHELLFISH")));
    }
}
