package com.hospital.backend.service.cssd;

import com.hospital.backend.model.cssd.CssdSterilizationCycle;
import com.hospital.backend.repository.cssd.CssdSterilizationCycleRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CssdSterilizationCycleService {

    private final CssdSterilizationCycleRepository repository;

    public CssdSterilizationCycle recordCycleCompletion(CssdSterilizationCycle cycle) {
        cycle.setStatus("CYCLE_COMPLETED_PENDING_RELEASE");
        cycle.setSterilizerTelemetryStatus("NOT_CONFIGURED");
        cycle.setCompletedAtUtc(Instant.now());
        return repository.save(cycle);
    }
}
