package com.hospital.backend.service.interop.fhir;

import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.LabResultWorkflowStatus;
import com.hospital.backend.enums.interop.ExchangeDirection;
import com.hospital.backend.enums.interop.FhirValidationOutcome;
import com.hospital.backend.exception.ResourceNotFoundException;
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
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class FhirExportService {

    private final PatientRepository patientRepository;
    private final LabResultRepository labResultRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final FhirPatientPractitionerMapper patientMapper;
    private final FhirDiagnosticReportMapper diagnosticReportMapper;
    private final FhirMedicationAllergyMapper medicationMapper;
    private final EhrConsentDirectiveService consentService;
    private final FhirExchangeRecordRepository exchangeRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    public Map<String, Object> exportPatientBundle(String patientId, Set<String> resourceTypes) {
        if (!authz.canAccessPatient(patientId)) {
            throw new AccessDeniedException("Access denied to patient FHIR export");
        }
        if (!consentService.isSharingPermitted(patientId)) {
            auditService.audit(patientId, "FhirExport", patientId,
                    ClinicalAuditAction.INTEROP_CONSENT_DECISION, "DENIED", null,
                    "FHIR export blocked: no ACTIVE SHARING consent directive");
            throw new AccessDeniedException("FHIR export denied: patient SHARING consent is not ACTIVE");
        }
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found: " + patientId));

        Set<String> filter = (resourceTypes == null || resourceTypes.isEmpty())
                ? Set.of("Patient", "DiagnosticReport", "MedicationRequest")
                : resourceTypes;

        List<Map<String, Object>> entries = new ArrayList<>();
        if (filter.contains("Patient")) {
            entries.add(Map.of("resource", patientMapper.toFhirPatient(patient)));
        }
        if (filter.contains("DiagnosticReport")) {
            labResultRepository.findAll().stream()
                    .filter(r -> patientId.equals(r.getPatientId()) && r.getWorkflowStatus() == LabResultWorkflowStatus.RELEASED)
                    .forEach(r -> entries.add(Map.of("resource", diagnosticReportMapper.toFhirDiagnosticReport(r))));
        }
        if (filter.contains("MedicationRequest")) {
            prescriptionRepository.findByPatientId(patientId)
                    .forEach(rx -> entries.add(Map.of("resource", medicationMapper.toFhirMedicationRequest(rx))));
        }

        Map<String, Object> bundle = new LinkedHashMap<>();
        bundle.put("resourceType", "Bundle");
        bundle.put("type", "collection");
        bundle.put("timestamp", Instant.now().toString());
        bundle.put("total", entries.size());
        bundle.put("entry", entries);

        User actor = authz.getCurrentUser();
        exchangeRepository.save(FhirExchangeRecord.builder()
                .direction(ExchangeDirection.OUTBOUND)
                .resourceType("Bundle")
                .patientId(patientId)
                .validationOutcome(FhirValidationOutcome.STRUCTURALLY_VALID)
                .payload(bundle)
                .actorUserId(actor.getId())
                .occurredAt(Instant.now())
                .build());
        auditService.audit(patientId, "FhirExport", patientId,
                ClinicalAuditAction.INTEROP_FHIR_EXPORTED, "SUCCESS", null,
                "Exported FHIR R4 Bundle with " + entries.size() + " entries");
        return bundle;
    }
}
