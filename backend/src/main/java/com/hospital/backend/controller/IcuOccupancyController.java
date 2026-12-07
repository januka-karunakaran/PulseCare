package com.hospital.backend.controller;

import com.hospital.backend.model.IcuBedAllocation;
import com.hospital.backend.service.IcuOccupancyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/icu/occupancy")
@RequiredArgsConstructor
public class IcuOccupancyController {

    private final IcuOccupancyService occupancyService;

    @PostMapping("/allocate")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<IcuBedAllocation> allocate(
            @RequestParam String bedId,
            @RequestParam String patientId,
            @RequestParam String encounterId,
            @RequestParam(required = false) String idempotencyKey,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(occupancyService.allocateBed(bedId, patientId, encounterId, idempotencyKey, actor));
    }

    @PostMapping("/{allocationId}/release")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<IcuBedAllocation> release(@PathVariable String allocationId) {
        return ResponseEntity.ok(occupancyService.releaseBed(allocationId));
    }
}
