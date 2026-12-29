package com.hospital.backend.controller.supplychain;

import com.hospital.backend.enums.RequisitionStatus;
import com.hospital.backend.model.supplychain.SupplyChainRequisition;
import com.hospital.backend.service.supplychain.SupplyChainRequisitionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supply-chain/requisitions")
@RequiredArgsConstructor
public class SupplyChainRequisitionController {

    private final SupplyChainRequisitionService requisitionService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<List<SupplyChainRequisition>> list(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam(required = false) RequisitionStatus status) {
        return ResponseEntity.ok(requisitionService.listRequisitions(facilityId, status));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<SupplyChainRequisition> create(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestBody SupplyChainRequisition req,
            Authentication auth) {
        String actor = auth != null ? auth.getName() : "SYSTEM";
        return ResponseEntity.ok(requisitionService.createRequisition(facilityId, req, actor, actor));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<SupplyChainRequisition> submit(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String id,
            Authentication auth) {
        String actor = auth != null ? auth.getName() : "SYSTEM";
        String role = auth != null && !auth.getAuthorities().isEmpty()
                ? auth.getAuthorities().iterator().next().getAuthority()
                : "STAFF";
        return ResponseEntity.ok(requisitionService.submitRequisition(facilityId, id, actor, role));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SupplyChainRequisition> approve(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String id,
            @RequestParam(required = false) String notes,
            Authentication auth) {
        String actor = auth != null ? auth.getName() : "SYSTEM";
        return ResponseEntity.ok(requisitionService.approveRequisition(facilityId, id, actor, "ROLE_ADMIN", notes));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SupplyChainRequisition> reject(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String id,
            @RequestParam String reason,
            Authentication auth) {
        String actor = auth != null ? auth.getName() : "SYSTEM";
        return ResponseEntity.ok(requisitionService.rejectRequisition(facilityId, id, actor, "ROLE_ADMIN", reason));
    }
}
