package com.hospital.backend.repository.transport;

import com.hospital.backend.model.transport.TransportEquipmentCustody;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface TransportEquipmentCustodyRepository extends MongoRepository<TransportEquipmentCustody, String> {
    Optional<TransportEquipmentCustody> findByEquipmentBarcode(String equipmentBarcode);
}
