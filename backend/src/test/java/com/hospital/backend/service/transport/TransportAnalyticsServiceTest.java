package com.hospital.backend.service.transport;

import com.hospital.backend.dto.transport.TransportAnalyticsSummaryDTO;
import com.hospital.backend.repository.transport.AmbulanceDispatchRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransportAnalyticsServiceTest {
    @Mock
    private AmbulanceDispatchRepository dispatchRepository;

    @InjectMocks
    private TransportAnalyticsService service;

    @Test
    void returnsUnavailableOnZeroDenominator() {
        when(dispatchRepository.count()).thenReturn(0L);
        TransportAnalyticsSummaryDTO dto = service.getSummary();
        assertEquals("UNAVAILABLE", dto.completionRateStatus());
        assertNull(dto.completionRatePercent());
    }
}
