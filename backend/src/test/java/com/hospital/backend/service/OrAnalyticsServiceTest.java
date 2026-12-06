package com.hospital.backend.service;

import com.hospital.backend.dto.or.OrAnalyticsSummaryDTO;
import com.hospital.backend.repository.SurgicalCaseRepository;
import com.hospital.backend.service.impl.OrAnalyticsServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrAnalyticsServiceTest {

    @Mock
    private SurgicalCaseRepository surgicalCaseRepository;

    @InjectMocks
    private OrAnalyticsServiceImpl service;

    @Test
    void getSummary_returnsUnavailableWhenZeroDenominator() {
        when(surgicalCaseRepository.count()).thenReturn(0L);
        OrAnalyticsSummaryDTO dto = service.getSummary();
        assertEquals("UNAVAILABLE", dto.getDataStatus());
        assertEquals(0L, dto.getTotalCases());
    }
}
