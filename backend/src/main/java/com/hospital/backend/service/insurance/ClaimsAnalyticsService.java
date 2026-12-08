package com.hospital.backend.service.insurance;

import com.hospital.backend.dto.insurance.ClaimsAnalyticsSummaryDTO;
import com.hospital.backend.repository.insurance.InsuranceClaimRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ClaimsAnalyticsService {
    private final InsuranceClaimRepository claimRepository;

    public ClaimsAnalyticsSummaryDTO getSummary() {
        long total = claimRepository.count();
        if (total == 0) {
            return new ClaimsAnalyticsSummaryDTO(0, 0, "UNAVAILABLE", null);
        }
        long clean = claimRepository.findAll().stream()
            .filter(c -> "READY_FOR_SUBMISSION".equals(c.getStatus()) || "ACKNOWLEDGED_BY_PAYER".equals(c.getStatus()))
            .count();
        double rate = (clean * 100.0) / total;
        return new ClaimsAnalyticsSummaryDTO(total, clean, "AVAILABLE", rate);
    }

    public String sanitizeCsvCell(String value) {
        if (value == null) return "";
        if (value.startsWith("=") || value.startsWith("+") || value.startsWith("-") || value.startsWith("@")) {
            return "'" + value;
        }
        return value;
    }
}
