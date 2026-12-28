package com.hospital.backend.service.interop.fhir;

import com.hospital.backend.enums.Role;
import com.hospital.backend.model.Patient;
import com.hospital.backend.model.User;
import com.hospital.backend.model.interop.FhirExchangeRecord;
import com.hospital.backend.repository.LabResultRepository;
import com.hospital.backend.repository.PatientRepository;
import com.hospital.backend.repository.PrescriptionRepository;
import com.hospital.backend.repository.interop.FhirExchangeRecordRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import com.hospital.backend.service.ehr.EhrConsentDirectiveService;
import org.junit.jupiter.api.BeforeEach;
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

@ExtendWith(MockitoExtension.class)
class FhirExportServiceTest {

    @Mock private PatientRepository patientRepository;
    @Mock private LabResultRepository labResultRepository;
    @Mock private PrescriptionRepository prescriptionRepository;
    @Mock private EhrConsentDirectiveService consentService;
    @Mock private FhirExchangeRecordRepository exchangeRepository;
    @Mock private AuthorizationService authz;
    @Mock private ClinicalAuditService auditService;

    private FhirExportService service;

    @BeforeEach
    void setUp() {
        service = new FhirExportService(
                patientRepository, labResultRepository, prescriptionRepository,
                new FhirPatientPractitionerMapper(), new FhirDiagnosticReportMapper(), new FhirMedicationAllergyMapper(),
                consentService, exchangeRepository, authz, auditService);
        lenient().when(authz.getCurrentUser()).thenReturn(User.builder().id("doc-1").role(Role.DOCTOR).build());
    }

    @Test
    void exportPatientBundle_deniesWhenConsentNotActive() {
        when(authz.canAccessPatient("pat-1")).thenReturn(true);
        when(consentService.isSharingPermitted("pat-1")).thenReturn(false);

        assertThrows(AccessDeniedException.class, () -> service.exportPatientBundle("pat-1", Set.of("Patient")));
    }

    @Test
    void exportPatientBundle_exportsCollectionWhenAuthorizedAndConsented() {
        when(authz.canAccessPatient("pat-1")).thenReturn(true);
        when(consentService.isSharingPermitted("pat-1")).thenReturn(true);
        when(patientRepository.findById("pat-1")).thenReturn(Optional.of(
                Patient.builder().id("pat-1").fullName("Test Patient").gender("FEMALE").build()));
        when(exchangeRepository.save(any(FhirExchangeRecord.class))).thenAnswer(inv -> inv.getArgument(0));

        Map<String, Object> bundle = service.exportPatientBundle("pat-1", Set.of("Patient"));
        assertEquals("Bundle", bundle.get("resourceType"));
        assertEquals(1, ((List<?>) bundle.get("entry")).size());
    }
}
