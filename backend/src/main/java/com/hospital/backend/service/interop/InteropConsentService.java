package com.hospital.backend.service.interop;

import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.model.User;
import com.hospital.backend.model.interop.InteropConsentDecision;
import com.hospital.backend.repository.interop.InteropConsentDecisionRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import com.hospital.backend.service.ehr.EhrConsentDirectiveService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InteropConsentService {

    private final EhrConsentDirectiveService ehrConsentService;
    private final InteropConsentDecisionRepository decisionRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    public InteropConsentDecision evaluateAndRecord(String patientId, String purpose, String targetOrganizationId) {
        boolean permitted = ehrConsentService.isSharingPermitted(patientId);
        User actor = authz.getCurrentUser();
        InteropConsentDecision saved = decisionRepository.save(InteropConsentDecision.builder()
                .patientId(patientId)
                .purpose(purpose != null ? purpose : "SHARING")
                .targetOrganizationId(targetOrganizationId)
                .permitted(permitted)
                .basis(permitted ? "ACTIVE_EHR_SHARING_DIRECTIVE" : "NO_ACTIVE_DIRECTIVE")
                .evaluatedByUserId(actor.getId())
                .evaluatedAt(Instant.now())
                .build());
        auditService.audit(patientId, "InteropConsentDecision", saved.getId(),
                ClinicalAuditAction.INTEROP_CONSENT_DECISION, permitted ? "PERMITTED" : "DENIED", null,
                "Consent check for " + saved.getPurpose() + " -> " + saved.getBasis());
        return saved;
    }

    public List<InteropConsentDecision> getDecisionsForPatient(String patientId) {
        return decisionRepository.findByPatientIdOrderByEvaluatedAtDesc(patientId);
    }

    public List<InteropConsentDecision> getRecentDecisions() {
        return decisionRepository.findTop50ByOrderByEvaluatedAtDesc();
    }
}
