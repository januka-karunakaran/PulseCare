package com.hospital.backend.service.impl;

import com.hospital.backend.dto.ed.EdAnalyticsSummaryDTO;
import com.hospital.backend.repository.EdVisitRepository;
import com.hospital.backend.service.EdAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EdAnalyticsServiceImpl implements EdAnalyticsService {

    private final EdVisitRepository edVisitRepository;

    @Override
    public EdAnalyticsSummaryDTO getSummary() {
        long total = edVisitRepository.count();
        return EdAnalyticsSummaryDTO.builder()
                .totalVisits(total)
                .dataStatus(total == 0 ? "UNAVAILABLE" : "COMPLETE")
                .build();
    }
}
