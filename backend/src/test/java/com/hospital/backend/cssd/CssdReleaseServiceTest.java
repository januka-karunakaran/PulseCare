package com.hospital.backend.cssd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.cssd.CssdSterilizationCycle;
import com.hospital.backend.repository.cssd.CssdSterilizationCycleRepository;
import com.hospital.backend.service.cssd.CssdReleaseService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class CssdReleaseServiceTest {

    @Test
    void failsClosedWhenIndicatorMissingOrFailed() {
        CssdSterilizationCycleRepository repo = mock(CssdSterilizationCycleRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        CssdSterilizationCycle cycle = CssdSterilizationCycle.builder().id("cyc-1").build();
        when(repo.findById("cyc-1")).thenReturn(Optional.of(cycle));

        CssdReleaseService service = new CssdReleaseService(repo);
        assertThrows(IllegalStateException.class, () -> service.releaseCycle("cyc-1", "sup-1", false));
        assertEquals("QUARANTINED_FAILED", cycle.getStatus());

        cycle.setIndicatorResultRef("IND-PASS-1");
        assertEquals("RELEASED_STERILE", service.releaseCycle("cyc-1", "sup-1", true).getStatus());
    }
}
