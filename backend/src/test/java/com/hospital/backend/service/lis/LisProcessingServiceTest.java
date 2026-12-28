package com.hospital.backend.service.lis;

import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.SpecimenStatus;
import com.hospital.backend.enums.lis.LisProcessingStage;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabProcessingRecord;
import com.hospital.backend.repository.LabSpecimenRepository;
import com.hospital.backend.repository.lis.LabProcessingRecordRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import org.junit.jupiter.api.BeforeEach;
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
class LisProcessingServiceTest {

    @Mock
    private LabProcessingRecordRepository processingRepository;
    @Mock
    private LabSpecimenRepository specimenRepository;
    @Mock
    private AuthorizationService authz;
    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private LisProcessingService service;

    @BeforeEach
    void setUp() {
        lenient().when(authz.getCurrentUser()).thenReturn(User.builder().id("tech-1").role(Role.LAB_TECH).build());
    }

    @Test
    void startProcessing_rejectsUnaccessionedSpecimen() {
        when(specimenRepository.findById("spc-1")).thenReturn(Optional.of(
                LabSpecimen.builder().id("spc-1").collectionStatus(SpecimenStatus.COLLECTED).build()));

        assertThrows(BadRequestException.class, () ->
                service.startProcessing("spc-1", "CBC", "INST-1", "Flow Cytometry"));
    }

    @Test
    void transitionStage_validatesAllowedTransitions() {
        when(specimenRepository.findById("spc-1")).thenReturn(Optional.of(
                LabSpecimen.builder().id("spc-1").labOrderId("ord-1").patientId("pat-1")
                        .collectionStatus(SpecimenStatus.ACCESSIONED).build()));
        when(processingRepository.save(any(LabProcessingRecord.class))).thenAnswer(inv -> {
            LabProcessingRecord r = inv.getArgument(0);
            if (r.getId() == null) r.setId("proc-1");
            return r;
        });

        LabProcessingRecord started = service.startProcessing("spc-1", "CBC", "INST-1", "Flow");
        assertEquals(LisProcessingStage.ANALYZING, started.getCurrentStage());

        when(processingRepository.findById("proc-1")).thenReturn(Optional.of(started));
        LabProcessingRecord completed = service.transitionStage("proc-1", LisProcessingStage.COMPLETED, "Done");
        assertEquals(LisProcessingStage.COMPLETED, completed.getCurrentStage());
        assertNotNull(completed.getCompletedAt());

        assertThrows(BadRequestException.class, () ->
                service.transitionStage("proc-1", LisProcessingStage.ANALYZING, "Reopen"));
    }
}
