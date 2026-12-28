package com.hospital.backend.service.lis;

import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.SpecimenStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.model.User;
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
class LisBarcodeServiceTest {

    @Mock
    private LabSpecimenRepository specimenRepository;
    @Mock
    private LabSpecimenEventRepository eventRepository;
    @Mock
    private AuthorizationService authz;

    @InjectMocks
    private LisBarcodeService service;

    @BeforeEach
    void setUp() {
        lenient().when(authz.getCurrentUser()).thenReturn(User.builder().id("tech-1").role(Role.LAB_TECH).build());
        lenient().when(authz.canAccessPatient(any())).thenReturn(true);
    }

    @Test
    void assignOrGenerateBarcode_rejectsDuplicateBarcode() {
        when(specimenRepository.findById("spc-1")).thenReturn(Optional.of(
                LabSpecimen.builder().id("spc-1").patientId("pat-1").collectionStatus(SpecimenStatus.COLLECTED).build()));
        when(specimenRepository.existsByBarcodeValue("BC-DUP001")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> service.assignOrGenerateBarcode("spc-1", "bc-dup001"));
    }

    @Test
    void lookupByBarcode_rejectsPatientMismatch() {
        when(specimenRepository.findByBarcodeValue("BC-123")).thenReturn(Optional.of(
                LabSpecimen.builder().id("spc-1").patientId("pat-1").barcodeValue("BC-123").build()));

        assertThrows(BadRequestException.class, () -> service.lookupByBarcode("BC-123", "pat-other"));
    }

    @Test
    void assignOrGenerateBarcode_generatesUniqueBarcode() {
        when(specimenRepository.findById("spc-1")).thenReturn(Optional.of(
                LabSpecimen.builder().id("spc-1").labOrderId("ord-1").patientId("pat-1").collectionStatus(SpecimenStatus.COLLECTED).build()));
        when(specimenRepository.existsByBarcodeValue(any())).thenReturn(false);
        when(specimenRepository.save(any(LabSpecimen.class))).thenAnswer(inv -> inv.getArgument(0));

        LabSpecimen updated = service.assignOrGenerateBarcode("spc-1", null);
        assertNotNull(updated.getBarcodeValue());
        assertTrue(updated.getBarcodeValue().startsWith("BC-"));
    }
}
