package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodUnit;
import com.hospital.backend.repository.bloodbank.BloodUnitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BloodUnitRegistryService {
    private final BloodUnitRepository unitRepository;

    public BloodUnit registerUnit(BloodUnit unit) {
        if (unitRepository.findByUnitBarcode(unit.getUnitBarcode()).isPresent()) {
            throw new IllegalStateException("Duplicate unit barcode: " + unit.getUnitBarcode());
        }
        unit.setAttachedPatientId(null);
        unit.setStatus("QUARANTINED");
        return unitRepository.save(unit);
    }

    public BloodUnit lookupByBarcode(String unitBarcode) {
        return unitRepository.findByUnitBarcode(unitBarcode)
            .orElseThrow(() -> new IllegalArgumentException("Blood unit not found: " + unitBarcode));
    }
}
