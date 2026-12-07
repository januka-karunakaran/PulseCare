package com.hospital.backend.controller.bloodbank;

import com.hospital.backend.dto.bloodbank.BloodBankAnalyticsSummaryDTO;
import com.hospital.backend.service.bloodbank.BloodBankAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/blood-bank/analytics")
@RequiredArgsConstructor
public class BloodBankAnalyticsController {
    private final BloodBankAnalyticsService analyticsService;

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN','TRANSFUSION_OFFICER','BLOOD_BANK_TECH')")
    public ResponseEntity<BloodBankAnalyticsSummaryDTO> getSummary() {
        return ResponseEntity.ok(analyticsService.getSummary());
    }
}
