package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodUnit;
import com.hospital.backend.repository.bloodbank.BloodUnitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class BloodUnitStateMachineService {
    private static final Set<String> TERMINAL_STATES = Set.of("DISCARDED", "EXPIRED", "RECALLED", "ADMINISTERED");

    private final BloodUnitRepository unitRepository;
    private final BloodScreeningService screeningService;

    public BloodUnit transition(String unitBarcode, String targetStatus) {
        BloodUnit unit = unitRepository.findByUnitBarcode(unitBarcode)
            .orElseThrow(() -> new IllegalArgumentException("Unit not found: " + unitBarcode));

        if (TERMINAL_STATES.contains(unit.getStatus())) {
            throw new IllegalStateException("Cannot transition from terminal state: " + unit.getStatus());
        }
        if ("AVAILABLE".equals(targetStatus) && !screeningService.isReleaseEligible(unitBarcode)) {
            throw new IllegalStateException("Unit failed screening gate for AVAILABLE transition");
        }
        unit.setStatus(targetStatus);
        return unitRepository.save(unit);
    }
}
