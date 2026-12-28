package com.hospital.backend.service.interop;

import com.hospital.backend.enums.interop.ExchangeDirection;
import com.hospital.backend.enums.interop.IntegrationTransactionStatus;
import com.hospital.backend.model.interop.IntegrationTransaction;
import com.hospital.backend.repository.interop.IntegrationTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class IntegrationTransactionService {

    private final IntegrationTransactionRepository transactionRepository;

    public IntegrationTransaction recordTransaction(
            String idempotencyKey,
            ExchangeDirection direction,
            String standard,
            String sourceOrganizationId,
            String destinationEndpointId,
            String resourceType,
            IntegrationTransactionStatus status,
            String errorMessage
    ) {
        Instant now = Instant.now();
        return transactionRepository.save(IntegrationTransaction.builder()
                .correlationId("TX-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase())
                .idempotencyKey(idempotencyKey)
                .direction(direction)
                .standard(standard)
                .sourceOrganizationId(sourceOrganizationId)
                .destinationEndpointId(destinationEndpointId)
                .resourceType(resourceType)
                .status(status)
                .errorMessage(errorMessage)
                .startedAt(now)
                .completedAt(status == IntegrationTransactionStatus.PROCESSED
                        || status == IntegrationTransactionStatus.EXPORTED
                        || status == IntegrationTransactionStatus.REJECTED ? now : null)
                .build());
    }

    public List<IntegrationTransaction> getRecent() {
        return transactionRepository.findTop50ByOrderByStartedAtDesc();
    }

    public List<IntegrationTransaction> getByStatus(IntegrationTransactionStatus status) {
        return transactionRepository.findByStatusOrderByStartedAtDesc(status);
    }
}
