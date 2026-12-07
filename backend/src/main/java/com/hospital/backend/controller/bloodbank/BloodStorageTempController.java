package com.hospital.backend.controller.bloodbank;

import com.hospital.backend.model.bloodbank.BloodStorageTempLog;
import com.hospital.backend.service.bloodbank.BloodStorageTempService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/blood-bank/storage-temps")
@RequiredArgsConstructor
public class BloodStorageTempController {
    private final BloodStorageTempService tempService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','BLOOD_BANK_TECH')")
    public ResponseEntity<BloodStorageTempLog> record(@RequestBody BloodStorageTempLog log) {
        return ResponseEntity.ok(tempService.recordLog(log));
    }
}
