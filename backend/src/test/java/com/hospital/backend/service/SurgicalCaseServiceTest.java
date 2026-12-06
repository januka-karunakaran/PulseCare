package com.hospital.backend.service;

import com.hospital.backend.dto.or.CreateSurgicalCaseRequest;
import com.hospital.backend.enums.SurgicalCaseStatus;
import com.hospital.backend.enums.SurgicalUrgency;
import com.hospital.backend.model.SurgicalCase;
import com.hospital.backend.repository.SurgicalCaseRepository;
import com.hospital.backend.service.impl.SurgicalCaseServiceImpl;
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
class SurgicalCaseServiceTest {

    @Mock
    private SurgicalCaseRepository surgicalCaseRepository;

    @InjectMocks
    private SurgicalCaseServiceImpl surgicalCaseService;

    @Test
    void createCase_returnsExistingOnDuplicateIdempotencyKey() {
        SurgicalCase existing = SurgicalCase.builder().id("c1").caseNumber("SC-12345678").build();
        when(surgicalCaseRepository.findByIdempotencyKey("idem-1")).thenReturn(Optional.of(existing));

        CreateSurgicalCaseRequest req = new CreateSurgicalCaseRequest();
        req.setIdempotencyKey("idem-1");
        req.setPatientId("p1");
        req.setEncounterId("e1");
        req.setProcedureCode("PROC-1");
        req.setProcedureName("Appendectomy");
        req.setUrgency(SurgicalUrgency.URGENT);
        req.setPrimarySurgeonId("doc1");

        SurgicalCase result = surgicalCaseService.createCase(req, "doc1");
        assertEquals("c1", result.getId());
        verify(surgicalCaseRepository, never()).save(any());
    }

    @Test
    void transitionStatus_rejectsForbiddenBackwardTransition() {
        SurgicalCase sc = SurgicalCase.builder().id("c1").status(SurgicalCaseStatus.COMPLETED).build();
        when(surgicalCaseRepository.findById("c1")).thenReturn(Optional.of(sc));

        assertThrows(IllegalStateException.class,
                () -> surgicalCaseService.transitionStatus("c1", SurgicalCaseStatus.SCHEDULED, null, "doc1"));
    }

    @Test
    void getCaseForActor_blocksPatientIdor() {
        SurgicalCase sc = SurgicalCase.builder().id("c1").patientId("patient-A").build();
        when(surgicalCaseRepository.findById("c1")).thenReturn(Optional.of(sc));

        assertThrows(AccessDeniedException.class,
                () -> surgicalCaseService.getCaseForActor("c1", "patient-B", false));
    }
}
