package com.hospital.backend.controller.bloodbank;

import com.hospital.backend.model.bloodbank.BloodUnit;
import com.hospital.backend.service.bloodbank.BloodUnitRegistryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/blood-bank/units")
@RequiredArgsConstructor
public class BloodUnitRegistryController {
    private final BloodUnitRegistryService registryService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','BLOOD_BANK_TECH')")
    public ResponseEntity<BloodUnit> register(@RequestBody BloodUnit unit) {
        return ResponseEntity.ok(registryService.registerUnit(unit));
    }

    @GetMapping("/{unitBarcode}")
    @PreAuthorize("hasAnyRole('ADMIN','BLOOD_BANK_TECH','TRANSFUSION_OFFICER','DOCTOR','NURSE')")
    public ResponseEntity<BloodUnit> lookup(@PathVariable String unitBarcode) {
        return ResponseEntity.ok(registryService.lookupByBarcode(unitBarcode));
    }
}
