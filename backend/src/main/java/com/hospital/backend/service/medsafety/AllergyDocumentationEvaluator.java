package com.hospital.backend.service.medsafety;

import com.hospital.backend.enums.medsafety.AllergyDocumentationState;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.ehr.EhrAllergyRecord;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AllergyDocumentationEvaluator {

    public void validateRecord(EhrAllergyRecord record) {
        if (record == null || record.getPatientId() == null || record.getPatientId().isBlank()) {
            throw new BadRequestException("patientId is required for allergy record");
        }
        if (!record.isNoKnownAllergiesConfirmed()
                && (record.getSubstance() == null || record.getSubstance().isBlank())) {
            throw new BadRequestException("Allergy substance is required unless noKnownAllergiesConfirmed is true");
        }
    }

    public AllergyDocumentationState classifyDocumentationState(List<EhrAllergyRecord> records) {
        if (records == null || records.isEmpty()) {
            return AllergyDocumentationState.ALLERGY_INFO_NOT_AVAILABLE;
        }
        boolean hasAllergen = records.stream()
                .anyMatch(r -> !r.isNoKnownAllergiesConfirmed() && r.getSubstance() != null && !r.getSubstance().isBlank());
        if (!hasAllergen) {
            boolean nkaConfirmed = records.stream().anyMatch(EhrAllergyRecord::isNoKnownAllergiesConfirmed);
            return nkaConfirmed
                    ? AllergyDocumentationState.NO_KNOWN_ALLERGIES_DOCUMENTED
                    : AllergyDocumentationState.ALLERGY_INFO_NOT_AVAILABLE;
        }
        boolean anyUnverified = records.stream()
                .anyMatch(r -> !r.isNoKnownAllergiesConfirmed() && !"VERIFIED".equalsIgnoreCase(r.getVerificationStatus()));
        return anyUnverified
                ? AllergyDocumentationState.ALLERGY_REQUIRES_VERIFICATION
                : AllergyDocumentationState.ALLERGY_RECORD_PRESENT;
    }
}
