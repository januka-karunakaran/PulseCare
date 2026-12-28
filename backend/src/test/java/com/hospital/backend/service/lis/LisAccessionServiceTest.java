package com.hospital.backend.service.lis;

import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.SpecimenStatus;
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
class LisAccessionServiceTest {

    @Mock
    private LabSpecimenRepository specimenRepository;
    @Mock
    private LabSpecimenEventRepository eventRepository;
    @Mock
    private AuthorizationService authz;
    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private LisAccessionService service;

    @BeforeEach
    void setUp() {
        lenient().when(authz.getCurrentUser()).thenReturn(User.builder().id("tech-1").role(Role.LAB_TECH).build());
    }

    @Test
    void accessionSpecimen_rejectsRejectedSpecimen() {
        when(specimenRepository.findById("spc-1")).thenReturn(Optional.of(
                LabSpecimen.builder().id("spc-1").collectionStatus(SpecimenStatus.REJECTED).build()));

        assertThrows(BadRequestException.class, () -> service.accessionSpecimen("spc-1", null));
    }

    @Test
    void accessionSpecimen_assignsAccessionNumberAndLogsEvent() {
        when(specimenRepository.findById("spc-1")).thenReturn(Optional.of(
                LabSpecimen.builder().id("spc-1").specimenNumber("SPC-1").labOrderId("ord-1")
                        .patientId("pat-1").collectionStatus(SpecimenStatus.COLLECTED).build()));
        when(specimenRepository.existsByAccessionNumber(any())).thenReturn(false);
        when(specimenRepository.save(any(LabSpecimen.class))).thenAnswer(inv -> inv.getArgument(0));

        LabSpecimen accessioned = service.accessionSpecimen("spc-1", null);
        assertEquals(SpecimenStatus.ACCESSIONED, accessioned.getCollectionStatus());
        assertNotNull(accessioned.getAccessionNumber());
        assertNotNull(accessioned.getAccessionedAt());
        verify(eventRepository).save(any(LabSpecimenEvent.class));
    }
}
