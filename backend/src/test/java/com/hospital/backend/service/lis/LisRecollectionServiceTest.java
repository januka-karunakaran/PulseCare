package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.LisCollectSpecimenRequest;
import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.SpecimenStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.SpecimenRecollectionRequest;
import com.hospital.backend.repository.LabSpecimenRepository;
import com.hospital.backend.repository.lis.LabSpecimenEventRepository;
import com.hospital.backend.repository.lis.SpecimenRecollectionRequestRepository;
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
class LisRecollectionServiceTest {

    @Mock
    private LabSpecimenRepository specimenRepository;
    @Mock
    private SpecimenRecollectionRequestRepository recollectionRepository;
    @Mock
    private LabSpecimenEventRepository eventRepository;
    @Mock
    private AuthorizationService authz;
    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private LisRecollectionService service;

    @BeforeEach
    void setUp() {
        lenient().when(authz.getCurrentUser()).thenReturn(User.builder().id("tech-1").role(Role.LAB_TECH).build());
    }

    @Test
    void requestRecollection_requiresRejectedStatus() {
        when(specimenRepository.findById("spc-1")).thenReturn(Optional.of(
                LabSpecimen.builder().id("spc-1").collectionStatus(SpecimenStatus.COLLECTED).build()));
        assertThrows(BadRequestException.class, () -> service.requestRecollection("spc-1", "Need redraw"));
    }

    @Test
    void completeRecollection_linksReplacementAndPreservesRejectedOriginal() {
        LabSpecimen original = LabSpecimen.builder()
                .id("spc-orig").specimenNumber("SPC-ORIG").labOrderId("ord-1").patientId("pat-1")
                .collectionStatus(SpecimenStatus.REJECTED).rejectionReason("Hemolyzed").build();
        SpecimenRecollectionRequest req = SpecimenRecollectionRequest.builder()
                .id("rec-1").originalSpecimenId("spc-orig").labOrderId("ord-1").patientId("pat-1").status("PENDING").build();
        when(recollectionRepository.findById("rec-1")).thenReturn(Optional.of(req));
        when(specimenRepository.findById("spc-orig")).thenReturn(Optional.of(original));
        when(specimenRepository.save(any(LabSpecimen.class))).thenAnswer(inv -> {
            LabSpecimen s = inv.getArgument(0);
            if (s.getId() == null) s.setId("spc-new");
            return s;
        });

        LabSpecimen replacement = service.completeRecollection("rec-1", LisCollectSpecimenRequest.builder()
                .expectedPatientId("pat-1")
                .specimenType("EDTA Blood")
                .build());

        assertEquals("spc-orig", replacement.getReplacedSpecimenId());
        assertEquals("spc-new", original.getReplacementSpecimenId());
        assertEquals(SpecimenStatus.REJECTED, original.getCollectionStatus());
        assertEquals("COMPLETED", req.getStatus());
        verify(specimenRepository, never()).delete(any());
    }
}
