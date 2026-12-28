package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.LisEnterResultRequest;
import com.hospital.backend.enums.LabOrderStatus;
import com.hospital.backend.enums.LabResultWorkflowStatus;
import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.SpecimenStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.LabOrder;
import com.hospital.backend.model.LabResult;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.model.LabTestDefinition;
import com.hospital.backend.model.User;
import com.hospital.backend.repository.LabOrderRepository;
import com.hospital.backend.repository.LabResultRepository;
import com.hospital.backend.repository.LabSpecimenRepository;
import com.hospital.backend.repository.LabTestDefinitionRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LisResultEntryServiceTest {

    @Mock
    private LabOrderRepository orderRepository;
    @Mock
    private LabSpecimenRepository specimenRepository;
    @Mock
    private LabTestDefinitionRepository testDefinitionRepository;
    @Mock
    private LabResultRepository resultRepository;
    @Mock
    private AuthorizationService authz;
    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private LisResultEntryService service;

    @BeforeEach
    void setUp() {
        lenient().when(authz.getCurrentUser()).thenReturn(User.builder().id("tech-1").role(Role.LAB_TECH).build());
    }

    @Test
    void enterResult_blocksSpecimenFromDifferentPatientOrOrder() {
        LabOrder order = LabOrder.builder().id("ord-1").patientId("pat-1").status(LabOrderStatus.IN_PROGRESS)
                .orderedTests(List.of(LabOrder.OrderedTestItem.builder().testCode("HGB").build())).build();
        LabSpecimen wrongSpecimen = LabSpecimen.builder().id("spc-9").labOrderId("ord-other").patientId("pat-2")
                .collectionStatus(SpecimenStatus.ACCESSIONED).build();
        when(orderRepository.findById("ord-1")).thenReturn(Optional.of(order));
        when(specimenRepository.findById("spc-9")).thenReturn(Optional.of(wrongSpecimen));

        assertThrows(BadRequestException.class, () -> service.enterResult("ord-1",
                LisEnterResultRequest.builder().specimenId("spc-9").testCode("HGB").resultType("NUMERIC").numericValue(13.5).unit("g/dL").build()));
    }

    @Test
    void enterResult_blocksRejectedSpecimen() {
        LabOrder order = LabOrder.builder().id("ord-1").patientId("pat-1").status(LabOrderStatus.IN_PROGRESS)
                .orderedTests(List.of(LabOrder.OrderedTestItem.builder().testCode("HGB").build())).build();
        LabSpecimen rejected = LabSpecimen.builder().id("spc-1").labOrderId("ord-1").patientId("pat-1")
                .collectionStatus(SpecimenStatus.REJECTED).build();
        when(orderRepository.findById("ord-1")).thenReturn(Optional.of(order));
        when(specimenRepository.findById("spc-1")).thenReturn(Optional.of(rejected));

        assertThrows(BadRequestException.class, () -> service.enterResult("ord-1",
                LisEnterResultRequest.builder().specimenId("spc-1").testCode("HGB").resultType("NUMERIC").numericValue(13.5).unit("g/dL").build()));
    }

    @Test
    void enterResult_succeedsWithValidOrderSpecimenAndNumericValue() {
        LabOrder order = LabOrder.builder().id("ord-1").orderNumber("LAB-1").patientId("pat-1").status(LabOrderStatus.IN_PROGRESS)
                .orderedTests(List.of(LabOrder.OrderedTestItem.builder().testCode("HGB").build())).build();
        LabSpecimen specimen = LabSpecimen.builder().id("spc-1").specimenNumber("SPC-1").labOrderId("ord-1").patientId("pat-1")
                .collectionStatus(SpecimenStatus.ACCESSIONED).build();
        LabTestDefinition def = LabTestDefinition.builder().id("def-1").testCode("HGB").testName("Hemoglobin")
                .defaultUnit("g/dL").version(2L).build();
        when(orderRepository.findById("ord-1")).thenReturn(Optional.of(order));
        when(specimenRepository.findById("spc-1")).thenReturn(Optional.of(specimen));
        when(testDefinitionRepository.findByTestCode("HGB")).thenReturn(Optional.of(def));
        when(resultRepository.save(any(LabResult.class))).thenAnswer(inv -> inv.getArgument(0));

        LabResult saved = service.enterResult("ord-1", LisEnterResultRequest.builder()
                .specimenId("spc-1").testCode("HGB").resultType("NUMERIC").numericValue(14.1).build());

        assertEquals(LabResultWorkflowStatus.ENTERED, saved.getWorkflowStatus());
        assertEquals("g/dL", saved.getUnit());
        assertEquals(2L, saved.getTestDefinitionVersion());
    }
}
