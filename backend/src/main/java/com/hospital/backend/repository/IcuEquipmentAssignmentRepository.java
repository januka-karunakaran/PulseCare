package com.hospital.backend.repository;

import com.hospital.backend.model.IcuEquipmentAssignment;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IcuEquipmentAssignmentRepository extends MongoRepository<IcuEquipmentAssignment, String> {
    boolean existsByEquipmentIdAndActiveTrue(String equipmentId);
}
