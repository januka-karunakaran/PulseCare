package com.hospital.backend.controller.lis;

import com.hospital.backend.dto.lis.CreateLisOrderRequest;
import com.hospital.backend.enums.LabOrderStatus;
import com.hospital.backend.model.LabOrder;
import com.hospital.backend.model.lis.LabOrderStatusHistory;
import com.hospital.backend.service.lis.LisOrderService;
import com.hospital.backend.service.lis.LisOrderWorkflowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lis/orders")
@RequiredArgsConstructor
public class LisOrderController {

    private final LisOrderService lisOrderService;
    private final LisOrderWorkflowService workflowService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<LabOrder> createOrder(@Valid @RequestBody CreateLisOrderRequest request) {
        return new ResponseEntity<>(lisOrderService.createOrder(request), HttpStatus.CREATED);
    }

    @GetMapping("/{orderId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH', 'PATIENT')")
    public ResponseEntity<LabOrder> getOrder(@PathVariable String orderId) {
        return ResponseEntity.ok(lisOrderService.getOrder(orderId));
    }

    @GetMapping("/patients/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH', 'PATIENT')")
    public ResponseEntity<List<LabOrder>> getPatientOrders(@PathVariable String patientId) {
        return ResponseEntity.ok(lisOrderService.getPatientOrders(patientId));
    }

    @PostMapping("/{orderId}/transition")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<LabOrder> transitionOrder(
            @PathVariable String orderId,
            @RequestParam LabOrderStatus targetStatus,
            @RequestParam(required = false) String reason
    ) {
        return ResponseEntity.ok(workflowService.transitionOrder(orderId, targetStatus, reason));
    }

    @GetMapping("/{orderId}/history")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<List<LabOrderStatusHistory>> getOrderHistory(@PathVariable String orderId) {
        return ResponseEntity.ok(workflowService.getOrderHistory(orderId));
    }
}
