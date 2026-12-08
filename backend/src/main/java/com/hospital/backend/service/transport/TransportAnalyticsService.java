package com.hospital.backend.service.transport;

import com.hospital.backend.dto.transport.TransportAnalyticsSummaryDTO;
import com.hospital.backend.repository.transport.AmbulanceDispatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransportAnalyticsService {
    private final AmbulanceDispatchRepository dispatchRepository;

    public TransportAnalyticsSummaryDTO getSummary() {
        long total = dispatchRepository.count();
        if (total == 0) {
            return new TransportAnalyticsSummaryDTO(0, 0, "UNAVAILABLE", null);
        }
        long completed = dispatchRepository.findAll().stream()
            .filter(d -> "COMPLETED".equals(d.getStatus()))
            .count();
        double rate = (completed * 100.0) / total;
        return new TransportAnalyticsSummaryDTO(total, completed, "AVAILABLE", rate);
    }
}
