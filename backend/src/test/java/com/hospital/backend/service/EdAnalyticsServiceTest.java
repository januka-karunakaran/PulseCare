package com.hospital.backend.service;

import com.hospital.backend.dto.ed.EdAnalyticsSummaryDTO;
import com.hospital.backend.repository.EdVisitRepository;
import com.hospital.backend.service.impl.EdAnalyticsServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EdAnalyticsServiceTest {

    @Mock
    private EdVisitRepository edVisitRepository;

    @InjectMocks
    private EdAnalyticsServiceImpl service;

    @Test
    void getSummary_returnsUnavailableOnZeroDenominator() {
        when(edVisitRepository.count()).thenReturn(0L);
        EdAnalyticsSummaryDTO dto = service.getSummary();
        assertEquals("UNAVAILABLE", dto.getDataStatus());
    }
}
