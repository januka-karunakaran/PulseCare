package com.hospital.backend.service.interop.fhir;

import com.hospital.backend.enums.LabOrderStatus;
import com.hospital.backend.enums.SpecimenStatus;
import com.hospital.backend.model.LabOrder;
import com.hospital.backend.model.LabSpecimen;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FhirLabOrderSpecimenMapperTest {

    private final FhirLabOrderSpecimenMapper mapper = new FhirLabOrderSpecimenMapper();

    @Test
    void toFhirServiceRequest_preservesOrderTraceability() {
        Map<String, Object> fhir = mapper.toFhirServiceRequest(LabOrder.builder()
                .id("ord-1").orderNumber("LAB-1").patientId("pat-1").encounterId("enc-1")
                .status(LabOrderStatus.ORDERED)
                .orderedTests(List.of(LabOrder.OrderedTestItem.builder().testCode("CBC").testName("Complete Blood Count").build()))
                .build());
        assertEquals("ServiceRequest", fhir.get("resourceType"));
        assertNotNull(fhir.get("code"));
    }

    @Test
    void toFhirSpecimen_preservesBarcodeAndAccession() {
        Map<String, Object> fhir = mapper.toFhirSpecimen(LabSpecimen.builder()
                .id("spc-1").specimenNumber("SPC-1").barcodeValue("BC-123").accessionNumber("ACC-99")
                .patientId("pat-1").labOrderId("ord-1").specimenType("EDTA").collectionStatus(SpecimenStatus.ACCESSIONED)
                .collectedAt(Instant.now()).build());
        assertEquals("Specimen", fhir.get("resourceType"));
        assertNotNull(fhir.get("accessionIdentifier"));
    }
}
