package com.hospital.backend.controller.bloodbank;

import com.hospital.backend.model.bloodbank.BloodGroupEvidence;
import com.hospital.backend.service.bloodbank.BloodGroupEvidenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/blood-bank/blood-group")
@RequiredArgsConstructor
public class BloodGroupEvidenceController {
    private final BloodGroupEvidenceService evidenceService;

    @PostMapping
    @PreAuthorize("hasAnyRole('LAB_TECH','BLOOD_BANK_TECH','TRANSFUSION_OFFICER')")
    public ResponseEntity<BloodGroupEvidence> record(@RequestBody BloodGroupEvidence evidence) {
        return ResponseEntity.ok(evidenceService.recordEvidence(evidence));
    }
}
