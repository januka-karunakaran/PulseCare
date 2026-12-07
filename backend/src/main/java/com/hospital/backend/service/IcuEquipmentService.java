package com.hospital.backend.service;

import com.hospital.backend.model.IcuEquipmentAssignment;

public interface IcuEquipmentService {
    IcuEquipmentAssignment assignEquipment(String equipmentId, String encounterId, String actorId);
}
