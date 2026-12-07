package com.hospital.backend.service;

import com.hospital.backend.dto.icu.IcuCensusSummaryDTO;

public interface IcuAnalyticsService {
    IcuCensusSummaryDTO getCensusSummary();
}
