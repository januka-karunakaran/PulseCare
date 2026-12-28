package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.CreateLisOrderRequest;
import com.hospital.backend.enums.LabOrderStatus;
import com.hospital.backend.enums.Role;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.ClinicalEncounter;
import com.hospital.backend.model.LabOrder;
import com.hospital.backend.model.LabTestDefinition;
import com.hospital.backend.model.Patient;
import com.hospital.backend.model.User;
import com.hospital.backend.repository.ClinicalEncounterRepository;
import com.hospital.backend.repository.LabOrderRepository;
import com.hospital.backend.repository.LabTestDefinitionRepository;
import com.hospital.backend.repository.PatientRepository;
import com.hospital.backend.repository.lis.LabOrderStatusHistoryRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LisOrderServiceTest {

    @Mock
    private LabOrderRepository labOrderRepository;
    @Mock
    private LabTestDefinitionRepository testDefinitionRepository;
    @Mock
    private PatientRepository patientRepository;
    @Mock
    private ClinicalEncounterRepository encounterRepository;
    @Mock
    private LabOrderStatusHistoryRepository orderHistoryRepository;
    @Mock
    private AuthorizationService authz;
    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private LisOrderService service;

    private Patient patient;
    private User doctor;

    @BeforeEach
    void setUp() {
        patient = Patient.builder().id("pat-1").build();
        doctor = User.builder().id("doc-1").role(Role.DOCTOR).build();
    }

    @Test
    void createOrder_rejectsEncounterBelongingToAnotherPatient() {
        when(patientRepository.findById("pat-1")).thenReturn(Optional.of(patient));
        when(encounterRepository.findById("enc-99")).thenReturn(Optional.of(
                ClinicalEncounter.builder().id("enc-99").patientId("pat-other").build()));

        assertThrows(BadRequestException.class, () -> service.createOrder(CreateLisOrderRequest.builder()
                .patientId("pat-1")
                .encounterId("enc-99")
                .testCodes(List.of("CBC"))
                .build()));
    }

    @Test
    void createOrder_succeedsAndRecordsInitialHistory() {
        when(patientRepository.findById("pat-1")).thenReturn(Optional.of(patient));
        when(testDefinitionRepository.findByTestCode("CBC")).thenReturn(Optional.of(
                LabTestDefinition.builder().testCode("CBC").testName("CBC").category("Hematology").specimenType("EDTA").active(true).build()));
        when(authz.getCurrentUser()).thenReturn(doctor);
        when(labOrderRepository.save(any(LabOrder.class))).thenAnswer(inv -> {
            LabOrder o = inv.getArgument(0);
            o.setId("ord-1");
            return o;
        });

        LabOrder created = service.createOrder(CreateLisOrderRequest.builder()
                .patientId("pat-1")
                .testCodes(List.of("cbc"))
                .build());

        assertEquals(LabOrderStatus.ORDERED, created.getStatus());
        assertEquals("pat-1", created.getPatientId());
    }

    @Test
    void getOrder_blocksUnauthorizedPatientAccess() {
        when(labOrderRepository.findById("ord-1")).thenReturn(Optional.of(
                LabOrder.builder().id("ord-1").patientId("pat-1").build()));
        when(authz.canAccessPatient("pat-1")).thenReturn(false);

        assertThrows(AccessDeniedException.class, () -> service.getOrder("ord-1"));
    }
}
