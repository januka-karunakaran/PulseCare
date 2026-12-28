package com.hospital.backend.service.interop.fhir;

import com.hospital.backend.enums.LabResultWorkflowStatus;
import com.hospital.backend.model.LabResult;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FhirDiagnosticReportMapperTest {

    private final FhirDiagnosticReportMapper mapper = new FhirDiagnosticReportMapper();

    @Test
    void toFhirDiagnosticReport_mapsVerificationAndReleaseStates() {
        LabResult released = LabResult.builder()
                .id("res-1").patientId("pat-1").labOrderId("ord-1").specimenId("spc-1")
                .testCode("K").testName("Potassium").resultValue("4.2").unit("mmol/L")
                .workflowStatus(LabResultWorkflowStatus.RELEASED)
                .authorizedByUserId("doc-1").releasedAt(Instant.now()).build();

        Map<String, Object> fhir = mapper.toFhirDiagnosticReport(released);
        assertEquals("DiagnosticReport", fhir.get("resourceType"));
        assertEquals("final", fhir.get("status"));
        assertNotNull(fhir.get("issued"));
        assertNotNull(fhir.get("resultsInterpreter"));

        released.setWorkflowStatus(LabResultWorkflowStatus.CORRECTED);
        assertEquals("amended", mapper.toFhirDiagnosticReport(released).get("status"));
    }
}
