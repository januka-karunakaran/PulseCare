package com.hospital.management.service.radiology;

import com.hospital.management.dto.radiology.RadiologyAnalyticsSummaryDTO;
import com.hospital.management.repository.radiology.RadiologyOrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RadiologyAnalyticsServiceTest {
    @Mock
    private RadiologyOrderRepository orderRepository;

    @InjectMocks
    private RadiologyAnalyticsService service;

    @Test
    void returnsUnavailableOnZeroDenominator() {
        when(orderRepository.count()).thenReturn(0L);
        RadiologyAnalyticsSummaryDTO dto = service.getSummary();
        assertEquals("UNAVAILABLE", dto.completionRateStatus());
        assertNull(dto.completionRatePercent());
    }
}
