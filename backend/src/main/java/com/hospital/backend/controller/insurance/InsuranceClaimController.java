package com.hospital.backend.controller.insurance;

import com.hospital.backend.model.insurance.InsuranceClaim;
import com.hospital.backend.service.insurance.InsuranceClaimService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/insurance/claims")
@RequiredArgsConstructor
public class InsuranceClaimController {
    private final InsuranceClaimService claimService;

    @PostMapping
    @PreAuthorize("hasAnyRole('BILLING_CLERK','INSURANCE_DESK','ADMIN')")
    public ResponseEntity<InsuranceClaim> create(@RequestBody InsuranceClaim claim) {
        return ResponseEntity.ok(claimService.createDraft(claim));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('BILLING_CLERK','INSURANCE_DESK','FINANCE_OFFICER','ADMIN')")
    public ResponseEntity<List<InsuranceClaim>> listByPatient(@PathVariable String patientId) {
        return ResponseEntity.ok(claimService.getForPatient(patientId, null, true));
    }
}
