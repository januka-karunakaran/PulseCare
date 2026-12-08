package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransportEquipmentCustody;
import com.hospital.backend.repository.transport.TransportEquipmentCustodyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransportEquipmentCustodyServiceTest {
    @Mock
    private TransportEquipmentCustodyRepository repository;

    @InjectMocks
    private TransportEquipmentCustodyService service;

    @Test
    void blocksRecalledEquipmentAssignment() {
        TransportEquipmentCustody eq = new TransportEquipmentCustody();
        eq.setEquipmentBarcode("O2-1");
        eq.setStatus("RECALLED");
        when(repository.findByEquipmentBarcode("O2-1")).thenReturn(Optional.of(eq));

        assertThrows(IllegalStateException.class, () -> service.assignToVehicle("O2-1", "AMB-1"));
    }
}
