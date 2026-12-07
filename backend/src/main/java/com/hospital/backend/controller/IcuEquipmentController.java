package com.hospital.backend.controller;

import com.hospital.backend.model.IcuEquipmentAssignment;
import com.hospital.backend.service.IcuEquipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/icu/equipment")
@RequiredArgsConstructor
public class IcuEquipmentController {

    private final IcuEquipmentService equipmentService;

    @PostMapping("/{equipmentId}/assign")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<IcuEquipmentAssignment> assign(
            @PathVariable String equipmentId,
            @RequestParam String encounterId,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(equipmentService.assignEquipment(equipmentId, encounterId, actor));
    }
}
