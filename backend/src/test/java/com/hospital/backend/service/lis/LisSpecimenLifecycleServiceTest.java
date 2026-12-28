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
class LisSpecimenLifecycleServiceTest {

    @Mock
    private LabSpecimenRepository specimenRepository;
    @Mock
    private LabSpecimenEventRepository eventRepository;
    @Mock
    private AuthorizationService authz;

    @InjectMocks
    private LisSpecimenLifecycleService service;

    @BeforeEach
    void setUp() {
        lenient().when(authz.getCurrentUser()).thenReturn(User.builder().id("tech-1").role(Role.LAB_TECH).build());
    }

    @Test
    void transitionStatus_movesAccessionedToInProcess() {
        LabSpecimen specimen = LabSpecimen.builder()
                .id("spc-1").labOrderId("ord-1").patientId("pat-1").collectionStatus(SpecimenStatus.ACCESSIONED).build();
        when(specimenRepository.findById("spc-1")).thenReturn(Optional.of(specimen));
        when(specimenRepository.save(any(LabSpecimen.class))).thenAnswer(inv -> inv.getArgument(0));

        LabSpecimen updated = service.transitionStatus("spc-1", SpecimenStatus.IN_PROCESS, "Loaded on analyzer");
        assertEquals(SpecimenStatus.IN_PROCESS, updated.getCollectionStatus());
        verify(eventRepository).save(any(LabSpecimenEvent.class));
    }

    @Test
    void transitionStatus_rejectsCompletedToInProcess() {
        LabSpecimen specimen = LabSpecimen.builder()
                .id("spc-1").collectionStatus(SpecimenStatus.COMPLETED).build();
        when(specimenRepository.findById("spc-1")).thenReturn(Optional.of(specimen));

        assertThrows(BadRequestException.class, () ->
                service.transitionStatus("spc-1", SpecimenStatus.IN_PROCESS, "Invalid"));
    }
}
