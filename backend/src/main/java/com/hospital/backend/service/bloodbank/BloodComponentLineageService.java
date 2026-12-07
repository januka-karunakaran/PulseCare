package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodComponentLineage;
import com.hospital.backend.repository.bloodbank.BloodComponentLineageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BloodComponentLineageService {
    private final BloodComponentLineageRepository lineageRepository;

    public BloodComponentLineage recordDivision(BloodComponentLineage lineage) {
        if (lineageRepository.findByChildUnitBarcode(lineage.getChildUnitBarcode()).isPresent()) {
            throw new IllegalStateException("Duplicate offspring unit barcode: " + lineage.getChildUnitBarcode());
        }
        return lineageRepository.save(lineage);
    }
}
