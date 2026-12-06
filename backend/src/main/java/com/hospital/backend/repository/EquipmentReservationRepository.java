package com.hospital.backend.repository;

import com.hospital.backend.enums.EquipmentReservationStatus;
import com.hospital.backend.model.EquipmentReservation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;
import java.util.List;

public interface EquipmentReservationRepository extends MongoRepository<EquipmentReservation, String> {
    List<EquipmentReservation> findByEquipmentSetIdAndStatusAndStartAtLessThanAndEndAtGreaterThan(
            String equipmentSetId, EquipmentReservationStatus status, Instant endAt, Instant startAt);
    List<EquipmentReservation> findByCaseIdAndStatus(String caseId, EquipmentReservationStatus status);
}
