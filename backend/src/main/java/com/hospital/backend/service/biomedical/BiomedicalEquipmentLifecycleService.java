package com.hospital.backend.service.biomedical;

import com.hospital.backend.model.biomedical.BiomedicalEquipment;
import com.hospital.backend.repository.biomedical.BiomedicalEquipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BiomedicalEquipmentLifecycleService {

    private final BiomedicalEquipmentRepository repository;

    public BiomedicalEquipment assignEquipment(String equipmentId) {
        BiomedicalEquipment eq = repository.findById(equipmentId)
                .orElseThrow(() -> new IllegalArgumentException("Equipment not found"));
        if (!"AVAILABLE".equals(eq.getLifecycleStatus())) {
            throw new IllegalStateException("Equipment is not AVAILABLE: " + eq.getLifecycleStatus());
        }
        eq.setLifecycleStatus("IN_USE");
        return repository.save(eq);
    }
}
