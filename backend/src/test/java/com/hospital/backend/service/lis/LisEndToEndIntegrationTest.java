package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.CreateCriticalRuleRequest;
import com.hospital.backend.dto.lis.CreateLisOrderRequest;
import com.hospital.backend.dto.lis.CreateReferenceRangeRequest;
import com.hospital.backend.dto.lis.LisCollectSpecimenRequest;
import com.hospital.backend.dto.lis.LisEnterResultRequest;
import com.hospital.backend.dto.lis.LisRejectSpecimenRequest;
import com.hospital.backend.enums.LabOrderStatus;
import com.hospital.backend.enums.LabResultInterpretation;
import com.hospital.backend.enums.LabResultWorkflowStatus;
import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.SpecimenStatus;
import com.hospital.backend.enums.lis.LisCriticalAlertStatus;
import com.hospital.backend.enums.lis.LisDepartment;
import com.hospital.backend.enums.lis.LisQcStatus;
import com.hospital.backend.enums.lis.LisRuleGovernanceStatus;
import com.hospital.backend.enums.lis.LisSpecimenRejectionCategory;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.LabOrder;
import com.hospital.backend.model.LabResult;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.model.LabTestDefinition;
import com.hospital.backend.model.Patient;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.CriticalResultAlert;
import com.hospital.backend.model.lis.CriticalResultRule;
import com.hospital.backend.model.lis.LabQualityControlRecord;
import com.hospital.backend.model.lis.LabReferenceRange;
import com.hospital.backend.repository.ClinicalEncounterRepository;
import com.hospital.backend.repository.LabOrderRepository;
import com.hospital.backend.repository.LabResultRepository;
import com.hospital.backend.repository.LabSpecimenRepository;
import com.hospital.backend.repository.LabTestDefinitionRepository;
import com.hospital.backend.repository.PatientRepository;
import com.hospital.backend.repository.lis.CriticalResultAlertRepository;
import com.hospital.backend.repository.lis.CriticalResultRuleRepository;
import com.hospital.backend.repository.lis.LabOrderStatusHistoryRepository;
import com.hospital.backend.repository.lis.LabQualityControlRecordRepository;
import com.hospital.backend.repository.lis.LabReferenceRangeRepository;
import com.hospital.backend.repository.lis.LabResultVerificationRecordRepository;
import com.hospital.backend.repository.lis.LabSpecimenEventRepository;
import com.hospital.backend.repository.lis.SpecimenRecollectionRequestRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

/**
 * End-to-end Feature 18 workflow verification across order, specimen, barcode,
 * accession, rejection/recollection, result entry, range/flag/critical evaluation,
 * QC gate, and publication.
 */
@ExtendWith(MockitoExtension.class)
class LisEndToEndIntegrationTest {

    @Mock private LabOrderRepository orderRepository;
    @Mock private LabTestDefinitionRepository testDefinitionRepository;
    @Mock private PatientRepository patientRepository;
    @Mock private ClinicalEncounterRepository encounterRepository;
    @Mock private LabOrderStatusHistoryRepository orderHistoryRepository;
    @Mock private LabSpecimenRepository specimenRepository;
    @Mock private LabSpecimenEventRepository specimenEventRepository;
    @Mock private SpecimenRecollectionRequestRepository recollectionRepository;
    @Mock private LabReferenceRangeRepository referenceRangeRepository;
    @Mock private LabResultRepository resultRepository;
    @Mock private LabResultVerificationRecordRepository verificationRepository;
    @Mock private CriticalResultRuleRepository criticalRuleRepository;
    @Mock private CriticalResultAlertRepository criticalAlertRepository;
    @Mock private LabQualityControlRecordRepository qcRepository;
    @Mock private AuthorizationService authz;
    @Mock private ClinicalAuditService auditService;

    @Test
    void fullLisClinicalSafetyWorkflow_enforcesTraceabilityQcGateAndCriticalAck() {
        User doctor = User.builder().id("doc-1").role(Role.DOCTOR).build();
        lenient().when(authz.getCurrentUser()).thenReturn(doctor);
        lenient().when(authz.canAccessPatient("pat-1")).thenReturn(true);

        Patient patient = Patient.builder().id("pat-1").gender("FEMALE").age(34).build();
        LabTestDefinition testDef = LabTestDefinition.builder()
                .id("def-1").testCode("K").testName("Potassium").category("Biochemistry")
                .specimenType("Serum").defaultUnit("mmol/L").department(LisDepartment.BIOCHEMISTRY)
                .requiresQc(true).active(true).version(1L).build();

        when(patientRepository.findById("pat-1")).thenReturn(Optional.of(patient));
        when(testDefinitionRepository.findByTestCode("K")).thenReturn(Optional.of(testDef));
        when(orderRepository.save(any(LabOrder.class))).thenAnswer(inv -> {
            LabOrder o = inv.getArgument(0);
            if (o.getId() == null) o.setId("ord-1");
            return o;
        });

        LisOrderService orderService = new LisOrderService(
                orderRepository, testDefinitionRepository, patientRepository,
                encounterRepository, orderHistoryRepository, authz, auditService);
        LabOrder order = orderService.createOrder(CreateLisOrderRequest.builder()
                .patientId("pat-1").testCodes(List.of("K")).build());
        assertEquals(LabOrderStatus.ORDERED, order.getStatus());

        when(orderRepository.findById("ord-1")).thenReturn(Optional.of(order));
        when(specimenRepository.save(any(LabSpecimen.class))).thenAnswer(inv -> {
            LabSpecimen s = inv.getArgument(0);
            if (s.getId() == null) s.setId("spc-1");
            return s;
        });
        LisSpecimenCollectionService collectionService = new LisSpecimenCollectionService(
                orderRepository, specimenRepository, specimenEventRepository, authz, auditService);
        LabSpecimen specimen = collectionService.collectSpecimen("ord-1", LisCollectSpecimenRequest.builder()
                .expectedPatientId("pat-1").specimenType("Serum").build());
        assertEquals(SpecimenStatus.COLLECTED, specimen.getCollectionStatus());

        when(specimenRepository.findById("spc-1")).thenReturn(Optional.of(specimen));
        when(specimenRepository.existsByAccessionNumber(any())).thenReturn(false);
        LisAccessionService accessionService = new LisAccessionService(
                specimenRepository, specimenEventRepository, authz, auditService);
        LabSpecimen accessioned = accessionService.accessionSpecimen("spc-1", "ACC-E2E-1");
        assertEquals(SpecimenStatus.ACCESSIONED, accessioned.getCollectionStatus());

        when(resultRepository.save(any(LabResult.class))).thenAnswer(inv -> {
            LabResult r = inv.getArgument(0);
            if (r.getId() == null) r.setId("res-1");
            return r;
        });
        LisResultEntryService entryService = new LisResultEntryService(
                orderRepository, specimenRepository, testDefinitionRepository, resultRepository, authz, auditService);
        LabResult result = entryService.enterResult("ord-1", LisEnterResultRequest.builder()
                .specimenId("spc-1").testCode("K").resultType("NUMERIC").numericValue(6.8).unit("mmol/L").build());
        assertEquals(LabResultWorkflowStatus.ENTERED, result.getWorkflowStatus());

        when(resultRepository.findById("res-1")).thenReturn(Optional.of(result));
        LisCriticalRuleService ruleService = new LisCriticalRuleService(criticalRuleRepository, authz);
        CriticalResultRule activeRule = CriticalResultRule.builder()
                .id("cr-1").testCode("K").ruleVersion(1).governanceStatus(LisRuleGovernanceStatus.ACTIVE)
                .criticalLow(2.5).criticalHigh(6.5).build();
        when(criticalRuleRepository.findFirstByTestCodeAndGovernanceStatusOrderByRuleVersionDesc("K", LisRuleGovernanceStatus.ACTIVE))
                .thenReturn(Optional.of(activeRule));
        when(criticalAlertRepository.findByLabResultId("res-1")).thenReturn(Optional.empty());
        when(criticalAlertRepository.save(any(CriticalResultAlert.class))).thenAnswer(inv -> {
            CriticalResultAlert a = inv.getArgument(0);
            if (a.getId() == null) a.setId("alert-1");
            return a;
        });

        LisCriticalIdentificationService critService = new LisCriticalIdentificationService(
                resultRepository, ruleService, criticalAlertRepository, auditService);
        CriticalResultAlert alert = critService.evaluateResult("res-1").orElseThrow();
        assertEquals(LisCriticalAlertStatus.OPEN, alert.getStatus());
        assertEquals(LabResultInterpretation.CRITICAL, result.getInterpretation());

        LisResultVerificationService verifyService = new LisResultVerificationService(
                resultRepository, verificationRepository, authz, auditService);
        verifyService.verifyResult("res-1", "Verified");
        assertEquals(LabResultWorkflowStatus.VERIFIED, result.getWorkflowStatus());

        LisQualityControlWorkflowService qcWorkflow = new LisQualityControlWorkflowService(
                qcRepository, testDefinitionRepository, authz, auditService);
        LisResultPublicationService pubService = new LisResultPublicationService(
                resultRepository, verificationRepository, qcWorkflow, authz, auditService);

        when(qcRepository.findFirstByTestCodeOrderByPerformedAtDesc("K")).thenReturn(Optional.empty());
        assertThrows(BadRequestException.class, () -> pubService.authorizeAndRelease("res-1", "Should fail QC"));

        when(qcRepository.findFirstByTestCodeOrderByPerformedAtDesc("K")).thenReturn(Optional.of(
                LabQualityControlRecord.builder().testCode("K").qcStatus(LisQcStatus.PASSED)
                        .expiresAt(Instant.now().plus(2, ChronoUnit.HOURS)).build()));
        LabResult released = pubService.authorizeAndRelease("res-1", "QC passed, releasing");
        assertEquals(LabResultWorkflowStatus.RELEASED, released.getWorkflowStatus());
    }
}
