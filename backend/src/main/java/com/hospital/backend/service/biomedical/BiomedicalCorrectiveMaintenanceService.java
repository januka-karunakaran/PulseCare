package com.hospital.backend.service.biomedical;

import com.hospital.backend.model.biomedical.BiomedicalEquipment;
import com.hospital.backend.repository.biomedical.BiomedicalEquipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BiomedicalCorrectiveMaintenanceService {

    private final BiomedicalEquipmentRepository repository;

    public BiomedicalEquipment returnToService(String equipmentId, boolean safetyVerified, String verifierId) {
        if (!safetyVerified || verifierId == null || verifierId.isBlank()) {
            throw new IllegalStateException("Authorized safety verification required before return to service");
        }
        BiomedicalEquipment eq = repository.findById(equipmentId)
                .orElseThrow(() -> new IllegalArgumentException("Equipment not found"));
        eq.setLifecycleStatus("AVAILABLE");
        return repository.save(eq);
    }
}
