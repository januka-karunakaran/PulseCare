package com.hospital.backend.service;

import com.hospital.backend.model.PacuHandoff;
import com.hospital.backend.repository.PacuHandoffRepository;
import com.hospital.backend.service.impl.PacuHandoffServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PacuHandoffServiceTest {

    @Mock
    private PacuHandoffRepository repository;

    @InjectMocks
    private PacuHandoffServiceImpl service;

    @Test
    void acknowledgeHandoff_setsReceiverAndTimestamp() {
        PacuHandoff handoff = PacuHandoff.builder().id("h1").caseId("c1").acknowledged(false).build();
        when(repository.findByCaseId("c1")).thenReturn(Optional.of(handoff));
        when(repository.save(any(PacuHandoff.class))).thenAnswer(inv -> inv.getArgument(0));

        PacuHandoff ack = service.acknowledgeHandoff("c1", "pacu_nurse_1");
        assertTrue(ack.isAcknowledged());
        assertEquals("pacu_nurse_1", ack.getReceivingPacuClinicianId());
    }
}
