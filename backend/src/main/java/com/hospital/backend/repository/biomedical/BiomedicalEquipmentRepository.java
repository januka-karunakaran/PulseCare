package com.hospital.backend.repository.biomedical;

import com.hospital.backend.model.biomedical.BiomedicalEquipment;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BiomedicalEquipmentRepository extends MongoRepository<BiomedicalEquipment, String> {
    Optional<BiomedicalEquipment> findByAssetTag(String assetTag);
    List<BiomedicalEquipment> findByFacilityId(String facilityId);
}
