package com.hospital.backend.service.interop.fhir;

import com.hospital.backend.dto.interop.TerminologyValidationResultDto;
import com.hospital.backend.model.interop.InteropConstants;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UnconfiguredTerminologyGatewayTest {

    private final UnconfiguredTerminologyGateway gateway = new UnconfiguredTerminologyGateway();

    @Test
    void validateCoding_explicitlyReportsUnavailableWithoutInventingMappings() {
        TerminologyValidationResultDto res = gateway.validateCoding("http://loinc.org", "718-7");
        assertFalse(res.isConfigured());
        assertFalse(res.isValidated());
        assertEquals(InteropConstants.TERMINOLOGY_UNAVAILABLE, res.getStatus());
    }
}
