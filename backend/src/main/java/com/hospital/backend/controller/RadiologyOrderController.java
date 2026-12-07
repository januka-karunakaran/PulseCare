package com.hospital.backend.controller;

import com.hospital.backend.model.RadiologyOrder;
import com.hospital.backend.service.RadiologyOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/radiology/orders")
@RequiredArgsConstructor
public class RadiologyOrderController {

    private final RadiologyOrderService orderService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<RadiologyOrder> create(
            @RequestParam String patientId,
            @RequestParam String encounterId,
            @RequestParam String siteId,
            @RequestParam String examCode,
            @RequestParam String modalityType,
            @RequestParam String clinicalIndication,
            @RequestParam(required = false) String idempotencyKey,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.createOrder(patientId, encounterId, siteId, examCode, modalityType, clinicalIndication, idempotencyKey, actor));
    }

    @GetMapping("/{orderId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'PATIENT')")
    public ResponseEntity<RadiologyOrder> getOrder(@PathVariable String orderId, Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "";
        boolean isStaffOrAdmin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> !a.getAuthority().equals("ROLE_PATIENT"));
        return ResponseEntity.ok(orderService.getOrderForActor(orderId, actor, isStaffOrAdmin));
    }

    @PostMapping("/{orderId}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<RadiologyOrder> cancelOrder(
            @PathVariable String orderId,
            @RequestParam String reason,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.ok(orderService.cancelOrder(orderId, reason, actor));
    }
}
