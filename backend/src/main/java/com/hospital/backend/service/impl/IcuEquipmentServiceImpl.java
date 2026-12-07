package com.hospital.backend.service.impl;

import com.hospital.backend.model.IcuEquipmentAssignment;
import com.hospital.backend.repository.IcuEquipmentAssignmentRepository;
import com.hospital.backend.service.IcuEquipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class IcuEquipmentServiceImpl implements IcuEquipmentService {

    private final IcuEquipmentAssignmentRepository repository;

    @Override
    public IcuEquipmentAssignment assignEquipment(String equipmentId, String encounterId, String actorId) {
        if (repository.existsByEquipmentIdAndActiveTrue(equipmentId)) {
            throw new IllegalStateException("ICU equipment is already assigned: " + equipmentId);
        }
        return repository.save(IcuEquipmentAssignment.builder()
                .equipmentId(equipmentId)
                .encounterId(encounterId)
                .active(true)
                .assignedBy(actorId)
                .assignedAt(Instant.now())
                .build());
    }
}
