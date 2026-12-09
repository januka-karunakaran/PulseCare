package com.hospital.backend.service.cssd;

import com.hospital.backend.model.cssd.CssdSterilizationCycle;
import com.hospital.backend.repository.cssd.CssdSterilizationCycleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CssdReleaseService {

    private final CssdSterilizationCycleRepository repository;

    public CssdSterilizationCycle releaseCycle(String cycleId, String supervisorId, boolean indicatorPassed) {
        if (supervisorId == null || supervisorId.isBlank()) {
            throw new SecurityException("Authorized CSSD supervisor required for release");
        }
        CssdSterilizationCycle cycle = repository.findById(cycleId)
                .orElseThrow(() -> new IllegalArgumentException("Cycle not found"));
        if (!indicatorPassed || cycle.getIndicatorResultRef() == null || cycle.getIndicatorResultRef().isBlank()) {
            cycle.setStatus("QUARANTINED_FAILED");
            repository.save(cycle);
            throw new IllegalStateException("Sterilization release blocked: indicator evidence missing or failed");
        }
        cycle.setStatus("RELEASED_STERILE");
        return repository.save(cycle);
    }
}
