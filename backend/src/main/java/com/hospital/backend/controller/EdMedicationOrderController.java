package com.hospital.backend.controller;

import com.hospital.backend.model.EdMedicationOrder;
import com.hospital.backend.service.EdMedicationOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ed/medication-orders")
@RequiredArgsConstructor
public class EdMedicationOrderController {

    private final EdMedicationOrderService orderService;

    @PostMapping("/{visitId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<EdMedicationOrder> createOrder(
            @PathVariable String visitId,
            @RequestParam String patientId,
            @RequestParam String medicationCode,
            @RequestParam String doseInstruction,
            @RequestParam boolean allergyReviewed,
            @RequestParam(required = false) String idempotencyKey,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.createOrder(visitId, patientId, medicationCode, doseInstruction, allergyReviewed, idempotencyKey, actor));
    }
}
