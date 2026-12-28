package com.hospital.backend.service.lis;

import com.hospital.backend.model.LabOrder;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.repository.LabOrderRepository;
import com.hospital.backend.repository.LabSpecimenRepository;
import com.hospital.backend.repository.lis.LabSpecimenEventRepository;
import com.hospital.backend.security.AuthorizationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LisSpecimenTrackingServiceTest {

    @Mock
    private LabSpecimenRepository specimenRepository;
    @Mock
    private LabOrderRepository orderRepository;
    @Mock
    private LabSpecimenEventRepository eventRepository;
    @Mock
    private AuthorizationService authz;

    @InjectMocks
    private LisSpecimenTrackingService service;

    @Test
    void getSpecimen_deniesUnauthorizedPatient() {
        when(specimenRepository.findById("spc-1")).thenReturn(Optional.of(
                LabSpecimen.builder().id("spc-1").patientId("pat-1").build()));
        when(authz.canAccessPatient("pat-1")).thenReturn(false);

        assertThrows(AccessDeniedException.class, () -> service.getSpecimen("spc-1"));
    }

    @Test
    void getByOrder_returnsSpecimensWhenAuthorized() {
        when(orderRepository.findById("ord-1")).thenReturn(Optional.of(
                LabOrder.builder().id("ord-1").patientId("pat-1").build()));
        when(authz.canAccessPatient("pat-1")).thenReturn(true);
        when(specimenRepository.findByLabOrderId("ord-1")).thenReturn(List.of(
                LabSpecimen.builder().id("spc-1").patientId("pat-1").build()));

        assertEquals(1, service.getByOrder("ord-1").size());
    }
}
