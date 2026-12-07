package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodSupplierIntake;
import com.hospital.backend.repository.bloodbank.BloodSupplierIntakeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BloodSupplierIntakeService {
    private final BloodSupplierIntakeRepository intakeRepository;

    public BloodSupplierIntake recordIntake(BloodSupplierIntake intake) {
        if (intakeRepository.findByExternalUnitId(intake.getExternalUnitId()).isPresent()) {
            throw new IllegalStateException("Duplicate external unit ID: " + intake.getExternalUnitId());
        }
        intake.setSourceIntegrationStatus("NOT_CONFIGURED_MANUAL_RECEIPT");
        return intakeRepository.save(intake);
    }
}
