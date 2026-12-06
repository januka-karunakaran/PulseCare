package com.hospital.backend.service.impl;

import com.hospital.backend.enums.EquipmentReservationStatus;
import com.hospital.backend.model.EquipmentReservation;
import com.hospital.backend.model.OrEquipmentSet;
import com.hospital.backend.repository.EquipmentReservationRepository;
import com.hospital.backend.repository.OrEquipmentSetRepository;
import com.hospital.backend.service.EquipmentReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EquipmentReservationServiceImpl implements EquipmentReservationService {

    private final EquipmentReservationRepository reservationRepository;
    private final OrEquipmentSetRepository equipmentSetRepository;

    @Override
    public EquipmentReservation reserveEquipment(String equipmentSetId, String caseId, Instant startAt, Instant endAt, String actorId) {
        OrEquipmentSet set = equipmentSetRepository.findById(equipmentSetId)
                .orElseThrow(() -> new IllegalArgumentException("Equipment set not found: " + equipmentSetId));
        if (!"HUMAN_VERIFIED_STERILE".equals(set.getSterilizationStatus())) {
            throw new IllegalStateException("Equipment set is not human-verified sterile: " + set.getSterilizationStatus());
        }
        List<EquipmentReservation> conflicts = reservationRepository
                .findByEquipmentSetIdAndStatusAndStartAtLessThanAndEndAtGreaterThan(
                        equipmentSetId, EquipmentReservationStatus.RESERVED, endAt, startAt);
        if (!conflicts.isEmpty()) {
            throw new IllegalStateException("Equipment set is already reserved in this time window");
        }
        EquipmentReservation res = EquipmentReservation.builder()
                .equipmentSetId(equipmentSetId)
                .caseId(caseId)
                .startAt(startAt)
                .endAt(endAt)
                .status(EquipmentReservationStatus.RESERVED)
                .updatedBy(actorId)
                .build();
        return reservationRepository.save(res);
    }

    @Override
    public List<EquipmentReservation> releaseCaseReservations(String caseId, String actorId) {
        List<EquipmentReservation> active = reservationRepository.findByCaseIdAndStatus(caseId, EquipmentReservationStatus.RESERVED);
        for (EquipmentReservation res : active) {
            res.setStatus(EquipmentReservationStatus.RELEASED);
            res.setUpdatedBy(actorId);
        }
        return reservationRepository.saveAll(active);
    }
}
