package com.hospital.backend.controller.bloodbank;

import com.hospital.backend.model.bloodbank.BloodComponentLineage;
import com.hospital.backend.service.bloodbank.BloodComponentLineageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/blood-bank/lineage")
@RequiredArgsConstructor
public class BloodComponentLineageController {
    private final BloodComponentLineageService lineageService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','BLOOD_BANK_TECH')")
    public ResponseEntity<BloodComponentLineage> record(@RequestBody BloodComponentLineage lineage) {
        return ResponseEntity.ok(lineageService.recordDivision(lineage));
    }
}
