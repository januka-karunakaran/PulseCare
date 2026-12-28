package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.LisCollectSpecimenRequest;
import com.hospital.backend.enums.LabOrderStatus;
import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.SpecimenStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.LabOrder;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabSpecimenEvent;
import com.hospital.backend.repository.LabOrderRepository;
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
class LisSpecimenCollectionServiceTest {

    @Mock
    private LabOrderRepository labOrderRepository;
    @Mock
    private LabSpecimenRepository specimenRepository;
    @Mock
    private LabSpecimenEventRepository eventRepository;
    @Mock
    private AuthorizationService authz;
    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private LisSpecimenCollectionService service;

    @BeforeEach
    void setUp() {
        lenient().when(authz.getCurrentUser()).thenReturn(User.builder().id("tech-1").role(Role.LAB_TECH).build());
    }

    @Test
    void collectSpecimen_rejectsPatientMismatch() {
        when(labOrderRepository.findById("ord-1")).thenReturn(Optional.of(
                LabOrder.builder().id("ord-1").patientId("pat-1").status(LabOrderStatus.ORDERED).build()));

        assertThrows(BadRequestException.class, () -> service.collectSpecimen("ord-1",
                LisCollectSpecimenRequest.builder()
                        .expectedPatientId("pat-wrong")
                        .specimenType("EDTA Blood")
                        .build()));
    }

    @Test
    void collectSpecimen_succeedsAndLogsEvent() {
        when(labOrderRepository.findById("ord-1")).thenReturn(Optional.of(
                LabOrder.builder().id("ord-1").orderNumber("LAB-100").patientId("pat-1").status(LabOrderStatus.ORDERED).build()));
        when(specimenRepository.save(any(LabSpecimen.class))).thenAnswer(inv -> {
            LabSpecimen s = inv.getArgument(0);
            s.setId("spc-1");
            return s;
        });

        LabSpecimen collected = service.collectSpecimen("ord-1",
                LisCollectSpecimenRequest.builder()
                        .expectedPatientId("pat-1")
                        .specimenType("EDTA Blood")
                        .sourceSite("Left Arm")
                        .containerType("Lavender Top")
                        .build());

        assertEquals(SpecimenStatus.COLLECTED, collected.getCollectionStatus());
        assertEquals("pat-1", collected.getPatientId());
        verify(eventRepository).save(any(LabSpecimenEvent.class));
    }
}
