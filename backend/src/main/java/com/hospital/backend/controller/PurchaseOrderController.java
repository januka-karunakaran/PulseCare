package com.hospital.backend.controller;

import com.hospital.backend.dto.procurement.*;
import com.hospital.backend.enums.PurchaseOrderStatus;
import com.hospital.backend.service.PurchaseOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pharmacy/purchase-orders")
@RequiredArgsConstructor
public class PurchaseOrderController {

    private final PurchaseOrderService poService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<PurchaseOrderResponseDTO> createPurchaseOrder(@Valid @RequestBody CreatePurchaseOrderRequest request) {
        PurchaseOrderResponseDTO created = poService.createPurchaseOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/from-requisition")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<PurchaseOrderResponseDTO> createFromRequisition(
            @RequestParam String requisitionId,
            @RequestParam String supplierId
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(poService.createPurchaseOrderFromRequisition(requisitionId, supplierId));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<Page<PurchaseOrderResponseDTO>> listPurchaseOrders(
            @RequestParam(required = false) PurchaseOrderStatus status,
            @RequestParam(required = false) String supplierId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        PageRequest pageRequest = PageRequest.of(page, Math.min(size, 100), sort);
        return ResponseEntity.ok(poService.listPurchaseOrders(status, supplierId, search, pageRequest));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<PurchaseOrderResponseDTO> getPurchaseOrderById(@PathVariable String id) {
        return ResponseEntity.ok(poService.getPurchaseOrderById(id));
    }

    @GetMapping("/number/{poNumber}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<PurchaseOrderResponseDTO> getPurchaseOrderByNumber(@PathVariable String poNumber) {
        return ResponseEntity.ok(poService.getPurchaseOrderByNumber(poNumber));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<PurchaseOrderResponseDTO> updatePurchaseOrder(
            @PathVariable String id,
            @Valid @RequestBody UpdatePurchaseOrderRequest request
    ) {
        return ResponseEntity.ok(poService.updatePurchaseOrder(id, request));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<PurchaseOrderResponseDTO> submitPurchaseOrder(@PathVariable String id) {
        return ResponseEntity.ok(poService.submitPurchaseOrder(id));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PurchaseOrderResponseDTO> approvePurchaseOrder(@PathVariable String id) {
        return ResponseEntity.ok(poService.approvePurchaseOrder(id));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PurchaseOrderResponseDTO> rejectPurchaseOrder(
            @PathVariable String id,
            @RequestParam(required = false) String reason
    ) {
        return ResponseEntity.ok(poService.rejectPurchaseOrder(id, reason));
    }

    @PostMapping("/{id}/amend")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PurchaseOrderResponseDTO> amendPurchaseOrder(
            @PathVariable String id,
            @Valid @RequestBody AmendPurchaseOrderRequest request
    ) {
        return ResponseEntity.ok(poService.amendPurchaseOrder(id, request));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<PurchaseOrderResponseDTO> cancelPurchaseOrder(
            @PathVariable String id,
            @RequestParam(required = false) String reason
    ) {
        return ResponseEntity.ok(poService.cancelPurchaseOrder(id, reason));
    }
}
