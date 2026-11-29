package com.hospital.backend.controller;

import com.hospital.backend.dto.procurement.*;
import com.hospital.backend.enums.RequisitionStatus;
import com.hospital.backend.service.PurchaseRequisitionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pharmacy/requisitions")
@RequiredArgsConstructor
public class PurchaseRequisitionController {

    private final PurchaseRequisitionService requisitionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<RequisitionResponseDTO> createRequisition(@Valid @RequestBody CreateRequisitionRequest request) {
        RequisitionResponseDTO created = requisitionService.createRequisition(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<Page<RequisitionResponseDTO>> listRequisitions(
            @RequestParam(required = false) RequisitionStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        PageRequest pageRequest = PageRequest.of(page, Math.min(size, 100), sort);
        return ResponseEntity.ok(requisitionService.listRequisitions(status, pageRequest));
    }

    @GetMapping("/recommendations")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<ReorderRecommendationDTO>> getReorderRecommendations() {
        return ResponseEntity.ok(requisitionService.getReorderRecommendations());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<RequisitionResponseDTO> getRequisitionById(@PathVariable String id) {
        return ResponseEntity.ok(requisitionService.getRequisitionById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<RequisitionResponseDTO> updateRequisition(
            @PathVariable String id,
            @Valid @RequestBody UpdateRequisitionRequest request
    ) {
        return ResponseEntity.ok(requisitionService.updateRequisition(id, request));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<RequisitionResponseDTO> submitRequisition(@PathVariable String id) {
        return ResponseEntity.ok(requisitionService.submitRequisition(id));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RequisitionResponseDTO> approveRequisition(
            @PathVariable String id,
            @RequestBody(required = false) ApproveRequisitionRequest request
    ) {
        return ResponseEntity.ok(requisitionService.approveRequisition(id, request));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RequisitionResponseDTO> rejectRequisition(
            @PathVariable String id,
            @Valid @RequestBody RejectRequisitionRequest request
    ) {
        return ResponseEntity.ok(requisitionService.rejectRequisition(id, request));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<RequisitionResponseDTO> cancelRequisition(@PathVariable String id) {
        return ResponseEntity.ok(requisitionService.cancelRequisition(id));
    }
}
