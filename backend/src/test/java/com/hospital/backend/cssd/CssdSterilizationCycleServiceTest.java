package com.hospital.backend.cssd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.cssd.CssdSterilizationCycle;
import com.hospital.backend.repository.cssd.CssdSterilizationCycleRepository;
import com.hospital.backend.service.cssd.CssdSterilizationCycleService;
import org.junit.jupiter.api.Test;

class CssdSterilizationCycleServiceTest {

    @Test
    void cycleCompletionRemainsPendingReleaseWithNotConfiguredTelemetry() {
        CssdSterilizationCycleRepository repo = mock(CssdSterilizationCycleRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        CssdSterilizationCycleService service = new CssdSterilizationCycleService(repo);

        var saved = service.recordCycleCompletion(CssdSterilizationCycle.builder().cycleCode("CYC-1").build());
        assertEquals("CYCLE_COMPLETED_PENDING_RELEASE", saved.getStatus());
        assertEquals("NOT_CONFIGURED", saved.getSterilizerTelemetryStatus());
    }
}
