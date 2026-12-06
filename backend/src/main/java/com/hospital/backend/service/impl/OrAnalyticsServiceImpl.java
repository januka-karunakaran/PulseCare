package com.hospital.backend.service.impl;

import com.hospital.backend.dto.or.OrAnalyticsSummaryDTO;
import com.hospital.backend.enums.SurgicalCaseStatus;
import com.hospital.backend.repository.SurgicalCaseRepository;
import com.hospital.backend.service.OrAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class OrAnalyticsServiceImpl implements OrAnalyticsService {

    private final SurgicalCaseRepository surgicalCaseRepository;

    @Override
    public OrAnalyticsSummaryDTO getSummary() {
        long total = surgicalCaseRepository.count();
        if (total == 0) {
            return OrAnalyticsSummaryDTO.builder()
                    .totalCases(0)
                    .cancelledCases(0)
                    .cancellationRate(BigDecimal.ZERO)
                    .dataStatus("UNAVAILABLE")
                    .build();
        }
        long cancelled = surgicalCaseRepository.findByStatus(SurgicalCaseStatus.CANCELLED, Pageable.unpaged()).getTotalElements();
        BigDecimal rate = BigDecimal.valueOf(cancelled)
                .divide(BigDecimal.valueOf(total), 4, RoundingMode.HALF_UP);
        return OrAnalyticsSummaryDTO.builder()
                .totalCases(total)
                .cancelledCases(cancelled)
                .cancellationRate(rate)
                .dataStatus("COMPLETE")
                .build();
    }
}
