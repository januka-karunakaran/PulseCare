package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.LisRejectSpecimenRequest;
import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.SpecimenStatus;
import com.hospital.backend.enums.lis.LisSpecimenRejectionCategory;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabSpecimenEvent;
import com.hospital.backend.repository.LabSpecimenRepository;
import com.hospital.backend.repository.lis.LabSpecimenEventRepository;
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
class LisSpecimenRejectionServiceTest {

    @Mock
    private LabSpecimenRepository specimenRepository;
    @Mock
    private LabSpecimenEventRepository eventRepository;
    @Mock
    private AuthorizationService authz;
    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private LisSpecimenRejectionService service;

    @BeforeEach
    void setUp() {
        lenient().when(authz.getCurrentUser()).thenReturn(User.builder().id("tech-1").role(Role.LAB_TECH).build());
    }

    @Test
    void rejectSpecimen_recordsGovernedCategoryAndPreservesSpecimen() {
        LabSpecimen specimen = LabSpecimen.builder()
                .id("spc-1").labOrderId("ord-1").patientId("pat-1").collectionStatus(SpecimenStatus.ACCESSIONED).build();
        when(specimenRepository.findById("spc-1")).thenReturn(Optional.of(specimen));
        when(specimenRepository.save(any(LabSpecimen.class))).thenAnswer(inv -> inv.getArgument(0));

        LabSpecimen rejected = service.rejectSpecimen("spc-1", LisRejectSpecimenRequest.builder()
                .rejectionCategory(LisSpecimenRejectionCategory.HEMOLYZED)
                .rejectionReason("Gross hemolysis observed on centrifugation")
                .build());

        assertEquals(SpecimenStatus.REJECTED, rejected.getCollectionStatus());
        assertEquals(LisSpecimenRejectionCategory.HEMOLYZED, rejected.getRejectionCategory());
        assertNotNull(rejected.getRejectedAt());
        verify(eventRepository).save(any(LabSpecimenEvent.class));
    }

    @Test
    void rejectSpecimen_blocksCompletedSpecimen() {
        when(specimenRepository.findById("spc-1")).thenReturn(Optional.of(
                LabSpecimen.builder().id("spc-1").collectionStatus(SpecimenStatus.COMPLETED).build()));
        assertThrows(BadRequestException.class, () -> service.rejectSpecimen("spc-1", LisRejectSpecimenRequest.builder()
                .rejectionCategory(LisSpecimenRejectionCategory.CLOTTED)
                .rejectionReason("Clotted")
                .build()));
    }
}
