package com.hospital.backend.controller.bloodbank;

import com.hospital.backend.model.bloodbank.BloodSupplierIntake;
import com.hospital.backend.service.bloodbank.BloodSupplierIntakeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/blood-bank/intake")
@RequiredArgsConstructor
public class BloodSupplierIntakeController {
    private final BloodSupplierIntakeService intakeService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','BLOOD_BANK_TECH')")
    public ResponseEntity<BloodSupplierIntake> recordIntake(@RequestBody BloodSupplierIntake intake) {
        return ResponseEntity.ok(intakeService.recordIntake(intake));
    }
}
