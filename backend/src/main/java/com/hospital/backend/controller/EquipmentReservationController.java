package com.hospital.backend.controller;

import com.hospital.backend.model.EquipmentReservation;
import com.hospital.backend.service.EquipmentReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/or/equipment")
@RequiredArgsConstructor
public class EquipmentReservationController {

    private final EquipmentReservationService equipmentReservationService;

    @PostMapping("/reserve")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<EquipmentReservation> reserve(
            @RequestParam String equipmentSetId,
            @RequestParam String caseId,
            @RequestParam Instant startAt,
            @RequestParam Instant endAt,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(equipmentReservationService.reserveEquipment(equipmentSetId, caseId, startAt, endAt, actor));
    }

    @PostMapping("/case/{caseId}/release")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<List<EquipmentReservation>> release(
            @PathVariable String caseId,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.ok(equipmentReservationService.releaseCaseReservations(caseId, actor));
    }
}
