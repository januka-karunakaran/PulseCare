package com.hospital.backend.service.interop;

import com.hospital.backend.dto.interop.InteropHealthSummaryDto;
import com.hospital.backend.enums.interop.IntegrationTransactionStatus;
import com.hospital.backend.model.interop.IntegrationTransaction;
import com.hospital.backend.repository.interop.ExternalHealthcareOrganizationRepository;
import com.hospital.backend.repository.interop.ExternalSystemRegistrationRepository;
import com.hospital.backend.repository.interop.IntegrationDeadLetterRecordRepository;
import com.hospital.backend.repository.interop.IntegrationEndpointRepository;
import com.hospital.backend.repository.interop.IntegrationTransactionRepository;
import com.hospital.backend.service.interop.fhir.TerminologyValidationGateway;
import com.hospital.backend.service.interop.hl7.Hl7TransportGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InteropMonitoringService {

    private final ExternalHealthcareOrganizationRepository orgRepository;
    private final ExternalSystemRegistrationRepository systemRepository;
    private final IntegrationEndpointRepository endpointRepository;
    private final IntegrationTransactionRepository transactionRepository;
    private final IntegrationDeadLetterRecordRepository deadLetterRepository;
    private final Hl7TransportGateway hl7Gateway;
    private final TerminologyValidationGateway terminologyGateway;

    public InteropHealthSummaryDto getHealthSummary() {
        List<IntegrationTransaction> txs = transactionRepository.findAll();
        long processed = txs.stream()
                .filter(t -> t.getStatus() == IntegrationTransactionStatus.PROCESSED
                        || t.getStatus() == IntegrationTransactionStatus.EXPORTED)
                .count();
        long failed = txs.stream()
                .filter(t -> t.getStatus() == IntegrationTransactionStatus.REJECTED
                        || t.getStatus() == IntegrationTransactionStatus.DEAD_LETTERED)
                .count();
        return InteropHealthSummaryDto.builder()
                .totalOrganizations(orgRepository.count())
                .totalSystems(systemRepository.count())
                .totalEndpoints(endpointRepository.count())
                .totalTransactions(txs.size())
                .processedTransactions(processed)
                .failedOrRejectedTransactions(failed)
                .activeDeadLetters(deadLetterRepository.findByReplayedFalseOrderByDeadLetteredAtDesc().size())
                .hl7GatewayStatus(hl7Gateway.getStatus().getStatus().name())
                .terminologyGatewayStatus(terminologyGateway.getStatus().getStatus())
                .build();
    }
}
