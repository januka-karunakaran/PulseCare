package com.hospital.backend.controller;

import com.hospital.backend.model.EdAmbulanceHandoff;
import com.hospital.backend.service.EdAmbulanceHandoffService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ed/ambulance-handoffs")
@RequiredArgsConstructor
public class EdAmbulanceHandoffController {

    private final EdAmbulanceHandoffService handoffService;

    @PostMapping("/{visitId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<EdAmbulanceHandoff> record(
            @PathVariable String visitId,
            @RequestParam String sbarSummary,
            @RequestParam String sendingCrew,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(handoffService.recordManualHandoff(visitId, sbarSummary, sendingCrew, actor));
    }
}
