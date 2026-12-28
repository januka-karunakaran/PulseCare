package com.hospital.backend.service.interop;

import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.interop.IntegrationTransactionStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.User;
import com.hospital.backend.model.interop.IntegrationDeadLetterRecord;
import com.hospital.backend.model.interop.IntegrationTransaction;
import com.hospital.backend.repository.interop.IntegrationDeadLetterRecordRepository;
import com.hospital.backend.repository.interop.IntegrationTransactionRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IntegrationRetryService {

    private final IntegrationTransactionRepository transactionRepository;
    private final IntegrationDeadLetterRecordRepository deadLetterRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    public IntegrationTransaction scheduleRetryOrDeadLetter(String transactionId, String errorReason, int maxAttempts) {
        IntegrationTransaction tx = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Integration transaction not found: " + transactionId));
        if (tx.getStatus() == IntegrationTransactionStatus.PROCESSED
                || tx.getStatus() == IntegrationTransactionStatus.DEAD_LETTERED) {
            throw new BadRequestException("Cannot retry transaction in status: " + tx.getStatus());
        }
        int nextAttempt = tx.getAttemptCount() + 1;
        tx.setAttemptCount(nextAttempt);
        tx.setErrorMessage(errorReason);
        if (nextAttempt >= maxAttempts) {
            tx.setStatus(IntegrationTransactionStatus.DEAD_LETTERED);
            IntegrationTransaction saved = transactionRepository.save(tx);
            deadLetterRepository.save(IntegrationDeadLetterRecord.builder()
                    .transactionId(saved.getId())
                    .correlationId(saved.getCorrelationId())
                    .standard(saved.getStandard())
                    .resourceType(saved.getResourceType())
                    .errorMessage(errorReason)
                    .attemptCount(nextAttempt)
                    .replayed(false)
                    .deadLetteredAt(Instant.now())
                    .build());
            auditService.audit(null, "IntegrationTransaction", saved.getId(),
                    ClinicalAuditAction.INTEROP_DEAD_LETTERED, "FAILED", saved.getCorrelationId(), errorReason);
            return saved;
        }
        tx.setStatus(IntegrationTransactionStatus.RETRY_SCHEDULED);
        return transactionRepository.save(tx);
    }

    public IntegrationDeadLetterRecord replayDeadLetter(String deadLetterId) {
        User actor = authz.getCurrentUser();
        if (actor.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Only ADMIN may replay dead-lettered integration messages");
        }
        IntegrationDeadLetterRecord dl = deadLetterRepository.findById(deadLetterId)
                .orElseThrow(() -> new ResourceNotFoundException("Dead-letter record not found: " + deadLetterId));
        if (dl.isReplayed()) {
            throw new BadRequestException("Dead-letter record has already been replayed");
        }
        dl.setReplayed(true);
        dl.setReplayedByUserId(actor.getId());
        dl.setReplayedAt(Instant.now());
        IntegrationDeadLetterRecord saved = deadLetterRepository.save(dl);

        transactionRepository.findById(dl.getTransactionId()).ifPresent(tx -> {
            tx.setStatus(IntegrationTransactionStatus.RETRY_SCHEDULED);
            transactionRepository.save(tx);
        });
        auditService.audit(null, "IntegrationDeadLetterRecord", saved.getId(),
                ClinicalAuditAction.INTEROP_RETRY_EXECUTED, "SUCCESS", saved.getCorrelationId(),
                "Replayed dead-letter transaction " + saved.getTransactionId());
        return saved;
    }

    public List<IntegrationDeadLetterRecord> getActiveDeadLetters() {
        return deadLetterRepository.findByReplayedFalseOrderByDeadLetteredAtDesc();
    }
}
