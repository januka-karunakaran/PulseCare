package com.hospital.backend.controller;

import com.hospital.backend.model.IcuFamilyCommunication;
import com.hospital.backend.service.IcuFamilyCommunicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/icu/family-comms")
@RequiredArgsConstructor
public class IcuFamilyCommunicationController {

    private final IcuFamilyCommunicationService commsService;

    @PostMapping("/{encounterId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<IcuFamilyCommunication> record(
            @PathVariable String encounterId,
            @RequestParam boolean consentVerified,
            @RequestParam String recipientRelationship,
            @RequestParam String summaryNote,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(commsService.recordUpdate(encounterId, consentVerified, recipientRelationship, summaryNote, actor));
    }
}
