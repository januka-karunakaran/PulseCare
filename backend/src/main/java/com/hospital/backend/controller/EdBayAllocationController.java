package com.hospital.backend.controller;

import com.hospital.backend.model.EdBayAllocation;
import com.hospital.backend.service.EdBayAllocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ed/bay-allocations")
@RequiredArgsConstructor
public class EdBayAllocationController {

    private final EdBayAllocationService allocationService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<EdBayAllocation> allocate(
            @RequestParam String bayId,
            @RequestParam String visitId,
            @RequestParam(required = false) String idempotencyKey,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(allocationService.allocateBay(bayId, visitId, idempotencyKey, actor));
    }

    @PostMapping("/{allocationId}/release")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<EdBayAllocation> release(@PathVariable String allocationId) {
        return ResponseEntity.ok(allocationService.releaseBay(allocationId));
    }
}
