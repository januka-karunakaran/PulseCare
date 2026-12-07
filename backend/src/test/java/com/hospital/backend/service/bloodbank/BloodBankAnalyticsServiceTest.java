package com.hospital.backend.service.bloodbank;

import com.hospital.backend.dto.bloodbank.BloodBankAnalyticsSummaryDTO;
import com.hospital.backend.repository.bloodbank.BloodUnitRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BloodBankAnalyticsServiceTest {
    @Mock
    private BloodUnitRepository unitRepository;

    @InjectMocks
    private BloodBankAnalyticsService service;

    @Test
    void returnsUnavailableOnZeroDenominator() {
        when(unitRepository.count()).thenReturn(0L);
        BloodBankAnalyticsSummaryDTO dto = service.getSummary();
        assertEquals("UNAVAILABLE", dto.availabilityRateStatus());
        assertNull(dto.availabilityRatePercent());
    }
}
