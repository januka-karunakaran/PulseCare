package com.hospital.backend.controller;

import com.hospital.backend.model.EdDiagnosticOrder;
import com.hospital.backend.service.EdDiagnosticOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ed/diagnostics")
@RequiredArgsConstructor
public class EdDiagnosticOrderController {

    private final EdDiagnosticOrderService orderService;

    @PostMapping("/{visitId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<EdDiagnosticOrder> placeOrder(
            @PathVariable String visitId,
            @RequestParam String patientId,
            @RequestParam String orderType,
            @RequestParam String testCode,
            @RequestParam(required = false) String idempotencyKey,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.placeOrder(visitId, patientId, orderType, testCode, idempotencyKey, actor));
    }
}
