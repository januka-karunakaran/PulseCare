package com.hospital.backend.service.ehr;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FhirDocumentBundleServiceTest {
    private final FhirDocumentBundleService service = new FhirDocumentBundleService();

    @Test
    @SuppressWarnings("unchecked")
    void placesCompositionFirstInDocumentBundle() {
        Map<String, Object> bundle = service.buildDocumentBundle("COMP-1", "PAT-1");
        assertEquals("document", bundle.get("type"));
        List<Map<String, Object>> entries = (List<Map<String, Object>>) bundle.get("entry");
        Map<String, Object> firstResource = (Map<String, Object>) entries.get(0).get("resource");
        assertEquals("Composition", firstResource.get("resourceType"));
    }
}
