package com.hospital.backend.service.interop.fhir;

import com.hospital.backend.enums.interop.FhirValidationOutcome;
import com.hospital.backend.model.interop.FhirValidationResult;
import com.hospital.backend.repository.interop.FhirValidationResultRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FhirValidationEngineServiceTest {

    @Mock
    private FhirValidationResultRepository validationRepository;

    private FhirValidationEngineService service;

    @BeforeEach
    void setUp() {
        service = new FhirValidationEngineService(new FhirBundleProcessingService(), validationRepository);
        when(validationRepository.save(any(FhirValidationResult.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void validate_returnsUnsupportedForUnknownResource() {
        FhirValidationResult res = service.validate(Map.of("resourceType", "CustomWidget"));
        assertEquals(FhirValidationOutcome.UNSUPPORTED, res.getOutcome());
    }

    @Test
    void validate_rejectsObservationMissingSubjectReference() {
        FhirValidationResult res = service.validate(Map.of(
                "resourceType", "Observation",
                "status", "final",
                "code", Map.of("text", "HR")
        ));
        assertEquals(FhirValidationOutcome.INVALID, res.getOutcome());
        assertFalse(res.getErrors().isEmpty());
    }

    @Test
    void validate_marksStructurallyValidObservation() {
        FhirValidationResult res = service.validate(Map.of(
                "resourceType", "Observation",
                "status", "final",
                "code", Map.of("text", "HR"),
                "subject", Map.of("reference", "Patient/pat-1")
        ));
        assertEquals(FhirValidationOutcome.STRUCTURALLY_VALID, res.getOutcome());
    }
}
