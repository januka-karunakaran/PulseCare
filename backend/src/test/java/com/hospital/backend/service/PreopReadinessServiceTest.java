package com.hospital.backend.service;

import com.hospital.backend.enums.ConsentReferenceStatus;
import com.hospital.backend.model.PreopReadinessRecord;
import com.hospital.backend.repository.PreopReadinessRepository;
import com.hospital.backend.service.impl.PreopReadinessServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PreopReadinessServiceTest {

    @Mock
    private PreopReadinessRepository preopRepository;

    @InjectMocks
    private PreopReadinessServiceImpl preopService;

    @Test
    void isReadyForRoutineProgression_falseWhenConsentWithdrawn() {
        PreopReadinessRecord rec = PreopReadinessRecord.builder()
                .caseId("c1")
                .consentStatus(ConsentReferenceStatus.WITHDRAWN)
                .anesthesiaAssessmentCompleted(true)
                .build();
        when(preopRepository.findByCaseId("c1")).thenReturn(Optional.of(rec));

        assertFalse(preopService.isReadyForRoutineProgression("c1"));
    }

    @Test
    void recordConsentReference_rejectsPatientMismatch() {
        PreopReadinessRecord rec = PreopReadinessRecord.builder().caseId("c1").patientId("p1").build();
        when(preopRepository.findByCaseId("c1")).thenReturn(Optional.of(rec));

        assertThrows(IllegalArgumentException.class,
                () -> preopService.recordConsentReference("c1", "p2", "DOC-1", "doc1"));
    }
}
