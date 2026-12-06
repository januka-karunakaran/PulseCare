package com.hospital.backend.service;

import com.hospital.backend.model.EquipmentReservation;

import java.time.Instant;
import java.util.List;

public interface EquipmentReservationService {
    EquipmentReservation reserveEquipment(String equipmentSetId, String caseId, Instant startAt, Instant endAt, String actorId);
    List<EquipmentReservation> releaseCaseReservations(String caseId, String actorId);
}
