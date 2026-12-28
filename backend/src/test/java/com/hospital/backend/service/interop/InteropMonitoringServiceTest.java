package com.hospital.backend.service.interop;

import com.hospital.backend.dto.interop.InteropHealthSummaryDto;
import com.hospital.backend.enums.interop.IntegrationTransactionStatus;
import com.hospital.backend.model.interop.IntegrationTransaction;
import com.hospital.backend.repository.interop.ExternalHealthcareOrganizationRepository;
import com.hospital.backend.repository.interop.ExternalSystemRegistrationRepository;
import com.hospital.backend.repository.interop.IntegrationDeadLetterRecordRepository;
import com.hospital.backend.repository.interop.IntegrationEndpointRepository;
import com.hospital.backend.repository.interop.IntegrationTransactionRepository;
import com.hospital.backend.service.interop.fhir.UnconfiguredTerminologyGateway;
import com.hospital.backend.service.interop.hl7.UnconfiguredHl7TransportGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InteropMonitoringServiceTest {

    @Mock private ExternalHealthcareOrganizationRepository orgRepository;
    @Mock private ExternalSystemRegistrationRepository systemRepository;
    @Mock private IntegrationEndpointRepository endpointRepository;
    @Mock private IntegrationTransactionRepository transactionRepository;
    @Mock private IntegrationDeadLetterRecordRepository deadLetterRepository;

    private InteropMonitoringService service;

    @BeforeEach
    void setUp() {
        service = new InteropMonitoringService(
                orgRepository, systemRepository, endpointRepository, transactionRepository, deadLetterRepository,
                new UnconfiguredHl7TransportGateway(), new UnconfiguredTerminologyGateway());
    }

    @Test
    void getHealthSummary_aggregatesCountsWithoutExposingPayloads() {
        when(orgRepository.count()).thenReturn(2L);
        when(systemRepository.count()).thenReturn(3L);
        when(endpointRepository.count()).thenReturn(4L);
        when(transactionRepository.findAll()).thenReturn(List.of(
                IntegrationTransaction.builder().status(IntegrationTransactionStatus.PROCESSED).build(),
                IntegrationTransaction.builder().status(IntegrationTransactionStatus.DEAD_LETTERED).build()
        ));
        when(deadLetterRepository.findByReplayedFalseOrderByDeadLetteredAtDesc()).thenReturn(List.of());

        InteropHealthSummaryDto summary = service.getHealthSummary();
        assertEquals(2L, summary.getTotalOrganizations());
        assertEquals(1L, summary.getProcessedTransactions());
        assertEquals(1L, summary.getFailedOrRejectedTransactions());
        assertEquals("NOT_CONFIGURED", summary.getHl7GatewayStatus());
    }
}
