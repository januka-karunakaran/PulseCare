package com.hospital.backend.service.insurance;

import com.hospital.backend.dto.insurance.ClaimsAnalyticsSummaryDTO;
import com.hospital.backend.repository.insurance.InsuranceClaimRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClaimsAnalyticsServiceTest {
    @Mock
    private InsuranceClaimRepository claimRepository;

    @InjectMocks
    private ClaimsAnalyticsService service;

    @Test
    void returnsUnavailableOnZeroDenominatorAndEscapesCsvFormula() {
        when(claimRepository.count()).thenReturn(0L);
        ClaimsAnalyticsSummaryDTO dto = service.getSummary();
        assertEquals("UNAVAILABLE", dto.cleanClaimRateStatus());
        assertNull(dto.cleanClaimRatePercent());
        assertEquals("'=CMD()", service.sanitizeCsvCell("=CMD()"));
    }
}
