package com.hospital.backend.service;

import com.hospital.backend.enums.EquipmentReservationStatus;
import com.hospital.backend.model.EquipmentReservation;
import com.hospital.backend.model.OrEquipmentSet;
import com.hospital.backend.repository.EquipmentReservationRepository;
import com.hospital.backend.repository.OrEquipmentSetRepository;
import com.hospital.backend.service.impl.EquipmentReservationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipmentReservationServiceTest {

    @Mock
    private EquipmentReservationRepository reservationRepository;
    @Mock
    private OrEquipmentSetRepository equipmentSetRepository;

    @InjectMocks
    private EquipmentReservationServiceImpl equipmentReservationService;

    @Test
    void reserveEquipment_rejectsUnverifiedSterilization() {
        OrEquipmentSet set = OrEquipmentSet.builder().id("eq1").sterilizationStatus("NOT_VERIFIED").build();
        when(equipmentSetRepository.findById("eq1")).thenReturn(Optional.of(set));

        assertThrows(IllegalStateException.class, () -> equipmentReservationService.reserveEquipment(
                "eq1", "c1", Instant.parse("2026-12-10T08:00:00Z"), Instant.parse("2026-12-10T10:00:00Z"), "nurse1"));
    }

    @Test
    void releaseCaseReservations_marksReservedAsReleased() {
        EquipmentReservation res = EquipmentReservation.builder().id("r1").caseId("c1").status(EquipmentReservationStatus.RESERVED).build();
        when(reservationRepository.findByCaseIdAndStatus("c1", EquipmentReservationStatus.RESERVED)).thenReturn(List.of(res));
        when(reservationRepository.saveAll(any())).thenAnswer(inv -> inv.getArgument(0));

        List<EquipmentReservation> released = equipmentReservationService.releaseCaseReservations("c1", "admin");
        assertEquals(EquipmentReservationStatus.RELEASED, released.get(0).getStatus());
    }
}
