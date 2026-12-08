package com.hospital.backend.controller.insurance;

import com.hospital.backend.model.insurance.InsurancePayer;
import com.hospital.backend.service.insurance.InsurancePayerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/insurance/payers")
@RequiredArgsConstructor
public class InsurancePayerController {
    private final InsurancePayerService payerService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InsurancePayer> create(@RequestBody InsurancePayer payer) {
        return ResponseEntity.ok(payerService.createPayer(payer));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','INSURANCE_DESK','BILLING_CLERK','FINANCE_OFFICER')")
    public ResponseEntity<List<InsurancePayer>> list() {
        return ResponseEntity.ok(payerService.listAll());
    }
}
