package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.AnalyzerProviderStatusDto;

public interface LabAnalyzerGateway {
    AnalyzerProviderStatusDto getStatus();
    boolean dispatchOrder(String instrumentId, String labOrderId);
}
