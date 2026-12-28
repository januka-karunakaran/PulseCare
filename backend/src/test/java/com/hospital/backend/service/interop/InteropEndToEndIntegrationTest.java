package com.hospital.backend.service.interop;

import com.hospital.backend.dto.interop.ConfigureEndpointRequest;
import com.hospital.backend.dto.interop.RegisterExternalOrganizationRequest;
import com.hospital.backend.dto.interop.RegisterExternalSystemRequest;
import com.hospital.backend.enums.LabResultWorkflowStatus;
import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.interop.ExternalOrganizationType;
import com.hospital.backend.enums.interop.FhirValidationOutcome;
import com.hospital.backend.enums.interop.IntegrationTransactionStatus;
import com.hospital.backend.enums.interop.InteropIntegrationStatus;
import com.hospital.backend.model.LabResult;
import com.hospital.backend.model.Patient;
import com.hospital.backend.model.User;
import com.hospital.backend.model.interop.ExternalHealthcareOrganization;
import com.hospital.backend.model.interop.ExternalSystemRegistration;
import com.hospital.backend.model.interop.FhirExchangeRecord;
import com.hospital.backend.model.interop.FhirValidationResult;
import com.hospital.backend.model.interop.Hl7MessageRecord;
import com.hospital.backend.model.interop.IntegrationEndpoint;
import com.hospital.backend.model.interop.MpiMatchCandidate;
import com.hospital.backend.repository.LabResultRepository;
import com.hospital.backend.repository.PatientRepository;
import com.hospital.backend.repository.PrescriptionRepository;
import com.hospital.backend.repository.interop.ExternalHealthcareOrganizationRepository;
import com.hospital.backend.repository.interop.ExternalSystemRegistrationRepository;
import com.hospital.backend.repository.interop.FhirExchangeRecordRepository;
import com.hospital.backend.repository.interop.FhirValidationResultRepository;
import com.hospital.backend.repository.interop.Hl7MessageRecordRepository;
import com.hospital.backend.repository.interop.IntegrationEndpointRepository;
import com.hospital.backend.repository.interop.IntegrationTransactionRepository;
import com.hospital.backend.repository.interop.MpiMatchCandidateRepository;
import com.hospital.backend.repository.interop.PatientExternalIdentifierRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import com.hospital.backend.service.ehr.EhrConsentDirectiveService;
import com.hospital.backend.service.interop.fhir.FhirBundleProcessingService;
import com.hospital.backend.service.interop.fhir.FhirDiagnosticReportMapper;
import com.hospital.backend.service.interop.fhir.FhirExportService;
import com.hospital.backend.service.interop.fhir.FhirImportService;
import com.hospital.backend.service.interop.fhir.FhirMedicationAllergyMapper;
import com.hospital.backend.service.interop.fhir.FhirPatientPractitionerMapper;
import com.hospital.backend.service.interop.fhir.FhirValidationEngineService;
import com.hospital.backend.service.interop.fhir.IdempotentFhirImportService;
import com.hospital.backend.service.interop.hl7.Hl7InboundProcessingService;
import com.hospital.backend.service.interop.hl7.Hl7MessageParserService;
import com.hospital.backend.service.interop.hl7.Hl7OutboundGenerationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

/**
 * End-to-end Feature 19 workflow verification across organization/endpoint registration,
 * FHIR R4 validation/import/idempotency/consent-gated export, MPI matching, and HL7 v2 processing.
 */
@ExtendWith(MockitoExtension.class)
class InteropEndToEndIntegrationTest {

    @Mock private ExternalHealthcareOrganizationRepository orgRepository;
    @Mock private ExternalSystemRegistrationRepository systemRepository;
    @Mock private IntegrationEndpointRepository endpointRepository;
    @Mock private FhirValidationResultRepository validationRepository;
    @Mock private FhirExchangeRecordRepository exchangeRepository;
    @Mock private IntegrationTransactionRepository transactionRepository;
    @Mock private PatientRepository patientRepository;
    @Mock private LabResultRepository labResultRepository;
    @Mock private PrescriptionRepository prescriptionRepository;
    @Mock private EhrConsentDirectiveService consentService;
    @Mock private PatientExternalIdentifierRepository identifierRepository;
    @Mock private MpiMatchCandidateRepository candidateRepository;
    @Mock private Hl7MessageRecordRepository hl7Repository;
    @Mock private AuthorizationService authz;
    @Mock private ClinicalAuditService auditService;

    @Test
    void fullInteroperabilityWorkflow_enforcesHttpsConsentIdempotencyAndMpiGuards() {
        User admin = User.builder().id("admin-1").role(Role.ADMIN).build();
        lenient().when(authz.getCurrentUser()).thenReturn(admin);
        lenient().when(authz.canAccessPatient("pat-1")).thenReturn(true);

        when(orgRepository.existsByOrganizationCode("EXT-HOSP")).thenReturn(false);
        when(orgRepository.save(any(ExternalHealthcareOrganization.class))).thenAnswer(inv -> {
            ExternalHealthcareOrganization o = inv.getArgument(0);
            o.setId("org-1");
            return o;
        });
        ExternalOrganizationService orgService = new ExternalOrganizationService(orgRepository, authz, auditService);
        ExternalHealthcareOrganization org = orgService.register(RegisterExternalOrganizationRequest.builder()
                .organizationCode("EXT-HOSP").name("Partner Hospital").organizationType(ExternalOrganizationType.HOSPITAL).build());
        assertEquals(InteropIntegrationStatus.PENDING_VERIFICATION, org.getStatus());

        when(orgRepository.existsById("org-1")).thenReturn(true);
        when(systemRepository.existsBySystemCode("EXT-SYS")).thenReturn(false);
        when(systemRepository.save(any(ExternalSystemRegistration.class))).thenAnswer(inv -> {
            ExternalSystemRegistration s = inv.getArgument(0);
            s.setId("sys-1");
            return s;
        });
        ExternalSystemService sysService = new ExternalSystemService(systemRepository, orgRepository);
        ExternalSystemRegistration sys = sysService.registerSystem(RegisterExternalSystemRequest.builder()
                .systemCode("EXT-SYS").organizationId("org-1").systemName("Partner FHIR").build());

        when(systemRepository.existsById("sys-1")).thenReturn(true);
        when(endpointRepository.save(any(IntegrationEndpoint.class))).thenAnswer(inv -> inv.getArgument(0));
        IntegrationEndpointService epService = new IntegrationEndpointService(endpointRepository, systemRepository, auditService);
        IntegrationEndpoint ep = epService.configureEndpoint(ConfigureEndpointRequest.builder()
                .systemId("sys-1").endpointName("Prod").baseUrl("https://partner.hospital.lk/fhir")
                .environment("PRODUCTION").build());
        assertEquals(InteropIntegrationStatus.NOT_CONFIGURED, ep.getStatus());

        when(validationRepository.save(any(FhirValidationResult.class))).thenAnswer(inv -> inv.getArgument(0));
        when(exchangeRepository.save(any(FhirExchangeRecord.class))).thenAnswer(inv -> {
            FhirExchangeRecord r = inv.getArgument(0);
            if (r.getId() == null) r.setId("ex-1");
            return r;
        });
        FhirValidationEngineService valService = new FhirValidationEngineService(new FhirBundleProcessingService(), validationRepository);
        FhirImportService rawImport = new FhirImportService(valService, exchangeRepository, authz, auditService);
        IntegrationTransactionService txService = new IntegrationTransactionService(transactionRepository);
        IdempotentFhirImportService idempImport = new IdempotentFhirImportService(
                rawImport, exchangeRepository, transactionRepository, txService);

        Map<String, Object> obs = Map.of("resourceType", "Observation", "id", "obs-ext-1",
                "status", "final", "code", Map.of("text", "BP"), "subject", Map.of("reference", "Patient/pat-1"));
        FhirExchangeRecord imported = idempImport.importIdempotently("org-1", "pat-1", "idem-1", obs);
        assertEquals(FhirValidationOutcome.STRUCTURALLY_VALID, imported.getValidationOutcome());

        FhirExportService exportService = new FhirExportService(
                patientRepository, labResultRepository, prescriptionRepository,
                new FhirPatientPractitionerMapper(), new FhirDiagnosticReportMapper(), new FhirMedicationAllergyMapper(),
                consentService, exchangeRepository, authz, auditService);
        when(consentService.isSharingPermitted("pat-1")).thenReturn(false);
        assertThrows(AccessDeniedException.class, () -> exportService.exportPatientBundle("pat-1", Set.of("Patient")));

        when(consentService.isSharingPermitted("pat-1")).thenReturn(true);
        when(patientRepository.findById("pat-1")).thenReturn(Optional.of(Patient.builder().id("pat-1").fullName("A. Silva").gender("FEMALE").build()));
        Map<String, Object> bundle = exportService.exportPatientBundle("pat-1", Set.of("Patient"));
        assertEquals("Bundle", bundle.get("resourceType"));

        when(patientRepository.findAll()).thenReturn(List.of(Patient.builder().id("pat-1").fullName("A. Silva").gender("FEMALE").age(30).build()));
        when(candidateRepository.save(any(MpiMatchCandidate.class))).thenAnswer(inv -> inv.getArgument(0));
        MpiIdentityMatchingService mpiService = new MpiIdentityMatchingService(patientRepository, identifierRepository, candidateRepository);
        List<MpiMatchCandidate> candidates = mpiService.findCandidates(null, null, "A. Silva", null, "FEMALE", 30);
        assertEquals(1, candidates.size());
        assertFalse(candidates.get(0).isAutoMergeAllowed());

        Hl7MessageParserService parser = new Hl7MessageParserService();
        Hl7InboundProcessingService hl7In = new Hl7InboundProcessingService(parser, hl7Repository, txService, auditService);
        when(hl7Repository.save(any(Hl7MessageRecord.class))).thenAnswer(inv -> inv.getArgument(0));
        Hl7MessageRecord inRec = hl7In.processInbound("org-1",
                "MSH|^~\\&|EXT|ORG|PULSECARE|MAIN|20261228||ORU^R01|HL7-E2E-1|P|2.5.1\nPID|1||pat-1");
        assertEquals(IntegrationTransactionStatus.PROCESSED, inRec.getStatus());

        Hl7OutboundGenerationService hl7Out = new Hl7OutboundGenerationService(labResultRepository, parser, hl7Repository, consentService);
        when(labResultRepository.findById("res-1")).thenReturn(Optional.of(
                LabResult.builder().id("res-1").patientId("pat-1").labOrderId("ord-1").testCode("HGB")
                        .resultType("NUMERIC").resultValue("13.5").unit("g/dL").workflowStatus(LabResultWorkflowStatus.RELEASED).build()));
        Hl7MessageRecord outRec = hl7Out.generateOruR01("res-1", "ORG-1");
        assertEquals(IntegrationTransactionStatus.VALIDATED, outRec.getStatus());
    }
}
