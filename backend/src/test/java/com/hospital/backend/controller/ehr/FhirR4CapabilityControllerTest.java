package com.hospital.backend.controller.ehr;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FhirR4CapabilityControllerTest {
    private final FhirR4CapabilityController controller = new FhirR4CapabilityController();

    @Test
    void reportsFhir401AndNotConfiguredExternalExchange() {
        var body = controller.capabilityStatement().getBody();
        assertEquals("4.0.1", body.get("fhirVersion"));
        assertEquals("NOT_CONFIGURED", body.get("externalExchange"));
    }
}
