package com.hospital.management.service.radiology;

import com.hospital.management.dto.radiology.RadiologyAnalyticsSummaryDTO;
import com.hospital.management.repository.radiology.RadiologyOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RadiologyAnalyticsService {
    private final RadiologyOrderRepository orderRepository;

    public RadiologyAnalyticsSummaryDTO getSummary() {
        long total = orderRepository.count();
        if (total == 0) {
            return new RadiologyAnalyticsSummaryDTO(0, 0, "UNAVAILABLE", null);
        }
        long completed = orderRepository.findAll().stream()
            .filter(o -> "FINALIZED".equals(o.getStatus()) || "COMPLETED".equals(o.getStatus()))
            .count();
        double rate = (completed * 100.0) / total;
        return new RadiologyAnalyticsSummaryDTO(total, completed, "AVAILABLE", rate);
    }
}
