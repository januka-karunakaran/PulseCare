package com.hospital.backend.service.medsafety;

import com.hospital.backend.enums.medsafety.AllergyDocumentationState;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.ehr.EhrAllergyRecord;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AllergyDocumentationEvaluatorTest {

    private final AllergyDocumentationEvaluator evaluator = new AllergyDocumentationEvaluator();

    @Test
    void missingAllergiesAreNeverTreatedAsConfirmedNka() {
        assertEquals(AllergyDocumentationState.ALLERGY_INFO_NOT_AVAILABLE,
                evaluator.classifyDocumentationState(List.of()));

        EhrAllergyRecord nka = new EhrAllergyRecord();
        nka.setPatientId("pat-1");
        nka.setNoKnownAllergiesConfirmed(true);
        assertEquals(AllergyDocumentationState.NO_KNOWN_ALLERGIES_DOCUMENTED,
                evaluator.classifyDocumentationState(List.of(nka)));
    }

    @Test
    void distinguishesVerifiedAndUnverifiedAllergiesAndRejectsBlankSubstance() {
        EhrAllergyRecord unverified = new EhrAllergyRecord();
        unverified.setPatientId("pat-1");
        unverified.setSubstance("Penicillin");
        assertEquals(AllergyDocumentationState.ALLERGY_REQUIRES_VERIFICATION,
                evaluator.classifyDocumentationState(List.of(unverified)));

        unverified.setVerificationStatus("VERIFIED");
        assertEquals(AllergyDocumentationState.ALLERGY_RECORD_PRESENT,
                evaluator.classifyDocumentationState(List.of(unverified)));

        EhrAllergyRecord invalid = new EhrAllergyRecord();
        invalid.setPatientId("pat-1");
        assertThrows(BadRequestException.class, () -> evaluator.validateRecord(invalid));
    }
}
