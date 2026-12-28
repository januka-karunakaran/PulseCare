package com.hospital.backend.controller.interop;

import com.hospital.backend.enums.interop.IntegrationTransactionStatus;
import com.hospital.backend.model.interop.IntegrationDeadLetterRecord;
import com.hospital.backend.model.interop.IntegrationTransaction;
import com.hospital.backend.service.interop.IntegrationRetryService;
import com.hospital.backend.service.interop.IntegrationTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interop/transactions")
@RequiredArgsConstructor
public class IntegrationTransactionController {

    private final IntegrationTransactionService transactionService;
    private final IntegrationRetryService retryService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<List<IntegrationTransaction>> getRecent(
            @RequestParam(required = false) IntegrationTransactionStatus status
    ) {
        if (status != null) {
            return ResponseEntity.ok(transactionService.getByStatus(status));
        }
        return ResponseEntity.ok(transactionService.getRecent());
    }

    @PostMapping("/{transactionId}/retry")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<IntegrationTransaction> scheduleRetry(
            @PathVariable String transactionId,
            @RequestParam(defaultValue = "Manual retry scheduled") String errorReason,
            @RequestParam(defaultValue = "3") int maxAttempts
    ) {
        return ResponseEntity.ok(retryService.scheduleRetryOrDeadLetter(transactionId, errorReason, maxAttempts));
    }

    @GetMapping("/dead-letters")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<List<IntegrationDeadLetterRecord>> getDeadLetters() {
        return ResponseEntity.ok(retryService.getActiveDeadLetters());
    }

    @PostMapping("/dead-letters/{deadLetterId}/replay")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<IntegrationDeadLetterRecord> replayDeadLetter(@PathVariable String deadLetterId) {
        return ResponseEntity.ok(retryService.replayDeadLetter(deadLetterId));
    }
}
