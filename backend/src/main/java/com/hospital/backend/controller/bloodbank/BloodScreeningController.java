package com.hospital.backend.controller.bloodbank;

import com.hospital.backend.model.bloodbank.BloodScreeningEvidence;
import com.hospital.backend.service.bloodbank.BloodScreeningService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/blood-bank/screening")
@RequiredArgsConstructor
public class BloodScreeningController {
    private final BloodScreeningService screeningService;

    @PostMapping
    @PreAuthorize("hasAnyRole('LAB_TECH','BLOOD_BANK_TECH','TRANSFUSION_OFFICER')")
    public ResponseEntity<BloodScreeningEvidence> record(@RequestBody BloodScreeningEvidence evidence) {
        return ResponseEntity.ok(screeningService.recordEvidence(evidence));
    }
}
