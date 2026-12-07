package com.hospital.backend.service.impl;

import com.hospital.backend.dto.icu.IcuCensusSummaryDTO;
import com.hospital.backend.repository.IcuBedRepository;
import com.hospital.backend.service.IcuAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IcuAnalyticsServiceImpl implements IcuAnalyticsService {

    private final IcuBedRepository icuBedRepository;

    @Override
    public IcuCensusSummaryDTO getCensusSummary() {
        long total = icuBedRepository.count();
        return IcuCensusSummaryDTO.builder()
                .totalBeds(total)
                .dataStatus(total == 0 ? "UNAVAILABLE" : "COMPLETE")
                .build();
    }
}
