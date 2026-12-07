package com.hospital.backend.service.bloodbank;

import com.hospital.backend.dto.bloodbank.BloodBankAnalyticsSummaryDTO;
import com.hospital.backend.repository.bloodbank.BloodUnitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BloodBankAnalyticsService {
    private final BloodUnitRepository unitRepository;

    public BloodBankAnalyticsSummaryDTO getSummary() {
        long total = unitRepository.count();
        if (total == 0) {
            return new BloodBankAnalyticsSummaryDTO(0, 0, 0, "UNAVAILABLE", null);
        }
        var all = unitRepository.findAll();
        long available = all.stream().filter(u -> "AVAILABLE".equals(u.getStatus())).count();
        long quarantined = all.stream().filter(u -> "QUARANTINED".equals(u.getStatus())).count();
        double rate = (available * 100.0) / total;
        return new BloodBankAnalyticsSummaryDTO(total, available, quarantined, "AVAILABLE", rate);
    }
}
