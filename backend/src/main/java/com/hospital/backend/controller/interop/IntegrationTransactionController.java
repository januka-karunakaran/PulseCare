package com.hospital.backend.controller.interop;

import com.hospital.backend.enums.interop.IntegrationTransactionStatus;
import com.hospital.backend.model.interop.IntegrationTransaction;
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
}
