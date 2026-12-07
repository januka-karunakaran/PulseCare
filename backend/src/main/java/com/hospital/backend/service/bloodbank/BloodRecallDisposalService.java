package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodUnit;
import com.hospital.backend.repository.bloodbank.BloodUnitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class BloodRecallDisposalService {
    private static final Set<String> INELIGIBLE_RETURN = Set.of("RECALLED", "EXPIRED", "DISCARDED");

    private final BloodUnitRepository unitRepository;

    public BloodUnit recallUnit(String unitBarcode) {
        BloodUnit unit = unitRepository.findByUnitBarcode(unitBarcode)
            .orElseThrow(() -> new IllegalArgumentException("Unit not found: " + unitBarcode));
        unit.setStatus("RECALLED");
        return unitRepository.save(unit);
    }

    public BloodUnit returnToStock(String unitBarcode, String authorizedBy) {
        if (authorizedBy == null || authorizedBy.isBlank()) {
            throw new IllegalArgumentException("Human authorization required for return to stock");
        }
        BloodUnit unit = unitRepository.findByUnitBarcode(unitBarcode)
            .orElseThrow(() -> new IllegalArgumentException("Unit not found: " + unitBarcode));
        if (INELIGIBLE_RETURN.contains(unit.getStatus())) {
            throw new IllegalStateException("Cannot return ineligible unit to stock: " + unit.getStatus());
        }
        unit.setStatus("AVAILABLE");
        unit.setAttachedPatientId(null);
        return unitRepository.save(unit);
    }
}
