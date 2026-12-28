package com.hospital.backend.service.interop;

import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.interop.IntegrationTransactionStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.User;
import com.hospital.backend.model.interop.IntegrationDeadLetterRecord;
import com.hospital.backend.model.interop.IntegrationTransaction;
import com.hospital.backend.repository.interop.IntegrationDeadLetterRecordRepository;
import com.hospital.backend.repository.interop.IntegrationTransactionRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IntegrationRetryServiceTest {

    @Mock private IntegrationTransactionRepository transactionRepository;
    @Mock private IntegrationDeadLetterRecordRepository deadLetterRepository;
    @Mock private AuthorizationService authz;
    @Mock private ClinicalAuditService auditService;

    @InjectMocks
    private IntegrationRetryService service;

    @Test
    void scheduleRetryOrDeadLetter_movesToDeadLetterAtMaxAttempts() {
        IntegrationTransaction tx = IntegrationTransaction.builder()
                .id("tx-1").correlationId("CORR-1").attemptCount(2)
                .status(IntegrationTransactionStatus.RETRY_SCHEDULED).build();
        when(transactionRepository.findById("tx-1")).thenReturn(Optional.of(tx));
        when(transactionRepository.save(any(IntegrationTransaction.class))).thenAnswer(inv -> inv.getArgument(0));

        IntegrationTransaction updated = service.scheduleRetryOrDeadLetter("tx-1", "Timeout", 3);
        assertEquals(IntegrationTransactionStatus.DEAD_LETTERED, updated.getStatus());
        verify(deadLetterRepository).save(any(IntegrationDeadLetterRecord.class));
    }

    @Test
    void replayDeadLetter_preventsDuplicateReplay() {
        when(authz.getCurrentUser()).thenReturn(User.builder().id("admin-1").role(Role.ADMIN).build());
        when(deadLetterRepository.findById("dl-1")).thenReturn(Optional.of(
                IntegrationDeadLetterRecord.builder().id("dl-1").replayed(true).build()));
        assertThrows(BadRequestException.class, () -> service.replayDeadLetter("dl-1"));
    }
}
