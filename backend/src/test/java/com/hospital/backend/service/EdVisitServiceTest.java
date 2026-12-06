package com.hospital.backend.service;

import com.hospital.backend.enums.EdVisitStatus;
import com.hospital.backend.model.EdVisit;
import com.hospital.backend.repository.EdVisitRepository;
import com.hospital.backend.service.impl.EdVisitServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EdVisitServiceTest {

    @Mock
    private EdVisitRepository repository;

    @InjectMocks
    private EdVisitServiceImpl service;

    @Test
    void createVisit_idempotentOnKey() {
        EdVisit existing = EdVisit.builder().id("v1").visitNumber("ED-12345678").build();
        when(repository.findByIdempotencyKey("k1")).thenReturn(Optional.of(existing));

        EdVisit res = service.createVisit("MAIN", "p1", "e1", "WALK_IN", "k1");
        assertEquals("v1", res.getId());
        verify(repository, never()).save(any());
    }

    @Test
    void transitionStatus_blocksTerminalState() {
        EdVisit v = EdVisit.builder().id("v1").status(EdVisitStatus.DISCHARGED).build();
        when(repository.findById("v1")).thenReturn(Optional.of(v));
        assertThrows(IllegalStateException.class, () -> service.transitionStatus("v1", EdVisitStatus.IN_TRIAGE));
    }

    @Test
    void getVisitForActor_blocksPatientIdor() {
        EdVisit v = EdVisit.builder().id("v1").patientId("p1").build();
        when(repository.findById("v1")).thenReturn(Optional.of(v));
        assertThrows(AccessDeniedException.class, () -> service.getVisitForActor("v1", "p2", false));
    }
}
