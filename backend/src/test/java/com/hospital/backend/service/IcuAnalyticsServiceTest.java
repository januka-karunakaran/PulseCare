package com.hospital.backend.service;

import com.hospital.backend.dto.icu.IcuCensusSummaryDTO;
import com.hospital.backend.repository.IcuBedRepository;
import com.hospital.backend.service.impl.IcuAnalyticsServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IcuAnalyticsServiceTest {

    @Mock
    private IcuBedRepository icuBedRepository;

    @InjectMocks
    private IcuAnalyticsServiceImpl service;

    @Test
    void getCensusSummary_returnsUnavailableOnZeroDenominator() {
        when(icuBedRepository.count()).thenReturn(0L);
        IcuCensusSummaryDTO dto = service.getCensusSummary();
        assertEquals("UNAVAILABLE", dto.getDataStatus());
    }
}
