package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.AnalyzerProviderStatusDto;
import com.hospital.backend.enums.lis.LisAnalyzerProviderStatus;
import com.hospital.backend.exception.BadRequestException;
import org.springframework.stereotype.Service;

/**
 * Default fail-closed analyzer gateway when no physical HL7/ASTM analyzer interface is configured.
 */
@Service
public class UnconfiguredLabAnalyzerGateway implements LabAnalyzerGateway {

    @Override
    public AnalyzerProviderStatusDto getStatus() {
        return AnalyzerProviderStatusDto.builder()
                .status(LisAnalyzerProviderStatus.NOT_CONFIGURED)
                .configured(false)
                .protocol("HL7v2 / ASTM E1394 (NOT_CONFIGURED)")
                .message("No physical laboratory analyzer interface is configured in this environment.")
                .build();
    }

    @Override
    public boolean dispatchOrder(String instrumentId, String labOrderId) {
        throw new BadRequestException("Analyzer hardware interface is NOT_CONFIGURED; manual processing required.");
    }
}
