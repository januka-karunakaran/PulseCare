package com.hospital.backend.service.biomedical;

import com.hospital.backend.model.biomedical.BiomedicalEquipment;
import com.hospital.backend.repository.biomedical.BiomedicalEquipmentRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BiomedicalEquipmentService {

    private final BiomedicalEquipmentRepository repository;

    public BiomedicalEquipment register(BiomedicalEquipment eq) {
        repository.findByAssetTag(eq.getAssetTag()).ifPresent(e -> {
            throw new IllegalStateException("Duplicate assetTag: " + eq.getAssetTag());
        });
        return repository.save(eq);
    }

    public List<BiomedicalEquipment> listByFacility(String facilityId) {
        return repository.findByFacilityId(facilityId);
    }
}
