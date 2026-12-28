package com.hospital.backend.controller.medsafety;

import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.medsafety.AllergyDocumentationState;
import com.hospital.backend.enums.medsafety.MedKnowledgeProviderStatus;
import com.hospital.backend.enums.medsafety.MedSafetyAlertStatus;
import com.hospital.backend.enums.medsafety.ReconciliationStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.medsafety.MedicationIdentity;
import com.hospital.backend.model.medsafety.MedicationSafetyAlert;
import com.hospital.backend.service.medsafety.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MedSafetyEndToEndIntegrationTest {

    @Autowired
    private MedicationSafetyAssessmentService assessmentService;

    @Autowired
    private MedSafetyAlertGenerationService alertGenerationService;

    @Autowired
    private PharmacistReviewService pharmacistReviewService;

    @Autowired
    private PrescriberAcknowledgementService prescriberAcknowledgementService;

    @Autowired
    private MedSafetyOverrideService overrideService;

    @Autowired
    private MedicationReconciliationService reconciliationService;

    @Autowired
    private MedicationReconciliationSignOffService signOffService;

    @Autowired
    private MedSafetyAuditService auditService;

    @Test
    void endToEndMedicationSafetyWorkflowAndSafeguardsWork() {
        String patientId = "pat-e2e-" + UUID.randomUUID();
        var meds = List.of(
                MedicationIdentity.builder().genericName("Amoxicillin").strength("500mg").form("Capsule").build(),
                MedicationIdentity.builder().genericName("amoxicillin").strength("500mg").form("capsule").build()
        );

        var agg = assessmentService.runAssessment(patientId, meds);
        assertTrue(agg.isIncompleteAssessment());
        assertEquals(AllergyDocumentationState.ALLERGY_INFO_NOT_AVAILABLE, agg.getAllergyAssessment().getDocumentationState());
        assertEquals(MedKnowledgeProviderStatus.NOT_CONFIGURED, agg.getInteractionAssessment().getProviderStatus());
        assertEquals(1, agg.getDuplicateFindings().size());

        List<MedicationSafetyAlert> alerts = alertGenerationService.generateFromAggregate(agg, "doc-1");
        assertFalse(alerts.isEmpty());
        String alertId = alerts.get(0).getId();

        var reviewed = pharmacistReviewService.recordPharmacistReview(alertId, "pharm-1", "Verified duplicate entry");
        assertEquals(MedSafetyAlertStatus.PHARMACIST_REVIEWED, reviewed.getStatus());

        var acked = prescriberAcknowledgementService.acknowledge(alertId, "doc-1", "Will discontinue duplicate");
        assertEquals(MedSafetyAlertStatus.PRESCRIBER_ACKNOWLEDGED, acked.getStatus());

        assertThrows(BadRequestException.class, () -> overrideService.overrideAlert(alertId, "doc-1", "short"));
        var overridden = overrideService.overrideAlert(alertId, "doc-1", "Patient transitioning regimens safely");
        assertEquals(MedSafetyAlertStatus.OVERRIDDEN, overridden.getStatus());

        var recon = reconciliationService.startReconciliation(patientId, "enc-1", "PATIENT_REPORTED", meds, "pharm-1");
        assertEquals(ReconciliationStatus.IN_PROGRESS, recon.getStatus());
        assertThrows(BadRequestException.class, () -> signOffService.signOff(recon.getId(), "pharm-1", "ok"));
        var signed = signOffService.signOff(recon.getId(), "pharm-1", "Reviewed all reported home medications with patient");
        assertEquals(ReconciliationStatus.SIGNED_OFF, signed.getStatus());

        auditService.record("doc-1", Role.DOCTOR, patientId, "MED_SAFETY_ALERT", alertId,
                ClinicalAuditAction.CLINICAL_RECORD_UPDATED, "SUCCESS", "E2E medication safety workflow");
        assertFalse(auditService.getPatientAuditHistory(patientId).isEmpty());
    }
}
