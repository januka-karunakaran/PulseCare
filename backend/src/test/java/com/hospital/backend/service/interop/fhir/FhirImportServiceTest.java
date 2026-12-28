package com.hospital.backend.service.interop.fhir;

import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.interop.ExchangeDirection;
import com.hospital.backend.enums.interop.FhirValidationOutcome;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.User;
import com.hospital.backend.model.interop.FhirExchangeRecord;
import com.hospital.backend.model.interop.FhirValidationResult;
import com.hospital.backend.repository.interop.FhirExchangeRecordRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FhirImportServiceTest {

    @Mock private FhirValidationEngineService validationService;
    @Mock private FhirExchangeRecordRepository exchangeRepository;
    @Mock private AuthorizationService authz;
    @Mock private ClinicalAuditService auditService;

    @InjectMocks
    private FhirImportService service;

    @Test
    void importResource_rejectsInvalidFhirResource() {
        when(validationService.validate(any())).thenReturn(FhirValidationResult.builder()
                .resourceType("Observation").outcome(FhirValidationOutcome.INVALID).errors(List.of("Missing subject")).build());
        assertThrows(BadRequestException.class, () -> service.importResource("ORG-1", "pat-1", Map.of("resourceType", "Observation")));
    }

    @Test
    void importResource_rejectsCrossPatientMismatch() {
        when(validationService.validate(any())).thenReturn(FhirValidationResult.builder()
                .resourceType("Observation").outcome(FhirValidationOutcome.STRUCTURALLY_VALID).build());
        assertThrows(BadRequestException.class, () -> service.importResource("ORG-1", "pat-1", Map.of(
                "resourceType", "Observation", "subject", Map.of("reference", "Patient/pat-other"))));
    }

    @Test
    void importResource_persistsValidResourceWithProvenance() {
        when(authz.getCurrentUser()).thenReturn(User.builder().id("doc-1").role(Role.DOCTOR).build());
        when(validationService.validate(any())).thenReturn(FhirValidationResult.builder()
                .resourceType("Observation").outcome(FhirValidationOutcome.STRUCTURALLY_VALID).build());
        when(exchangeRepository.save(any(FhirExchangeRecord.class))).thenAnswer(inv -> inv.getArgument(0));

        FhirExchangeRecord rec = service.importResource("ORG-1", "pat-1", Map.of(
                "resourceType", "Observation", "id", "ext-obs-1", "subject", Map.of("reference", "Patient/pat-1")));
        assertEquals(ExchangeDirection.INBOUND, rec.getDirection());
        assertEquals("ORG-1", rec.getSourceOrganizationId());
        assertEquals("ext-obs-1", rec.getExternalResourceId());
    }
}
