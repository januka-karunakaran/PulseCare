package com.hospital.backend.service.interop.fhir;

import com.hospital.backend.enums.interop.IntegrationTransactionStatus;
import com.hospital.backend.model.interop.FhirExchangeRecord;
import com.hospital.backend.repository.interop.FhirExchangeRecordRepository;
import com.hospital.backend.repository.interop.IntegrationTransactionRepository;
import com.hospital.backend.service.interop.IntegrationTransactionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IdempotentFhirImportServiceTest {

    @Mock private FhirImportService importService;
    @Mock private FhirExchangeRecordRepository exchangeRepository;
    @Mock private IntegrationTransactionRepository transactionRepository;
    @Mock private IntegrationTransactionService transactionService;

    @InjectMocks
    private IdempotentFhirImportService service;

    @Test
    void importIdempotently_returnsExistingAndRecordsDuplicateIgnored() {
        FhirExchangeRecord existing = FhirExchangeRecord.builder()
                .id("ex-1").sourceOrganizationId("ORG-1").externalResourceId("obs-99").resourceType("Observation").build();
        when(transactionRepository.findByIdempotencyKey("key-1")).thenReturn(Optional.empty());
        when(exchangeRepository.findBySourceOrganizationIdAndExternalResourceIdAndResourceType("ORG-1", "obs-99", "Observation"))
                .thenReturn(Optional.of(existing));

        FhirExchangeRecord res = service.importIdempotently("ORG-1", "pat-1", "key-1", Map.of(
                "resourceType", "Observation", "id", "obs-99"));

        assertEquals("ex-1", res.getId());
        verify(importService, never()).importResource(any(), any(), any());
        verify(transactionService).recordTransaction(isNull(), any(), eq("FHIR_R4"), eq("ORG-1"), isNull(),
                eq("Observation"), eq(IntegrationTransactionStatus.DUPLICATE_IGNORED), anyString());
    }
}
