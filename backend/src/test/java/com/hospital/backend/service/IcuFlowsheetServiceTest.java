package com.hospital.backend.service;

import com.hospital.backend.dto.icu.IcuFlowsheetWindowDTO;
import com.hospital.backend.repository.IcuObservationRepository;
import com.hospital.backend.service.impl.IcuFlowsheetServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IcuFlowsheetServiceTest {

    @Mock
    private IcuObservationRepository observationRepository;

    @InjectMocks
    private IcuFlowsheetServiceImpl service;

    @Test
    void getWindow_marksNoObservationsExplicitly() {
        when(observationRepository.findByEncounterIdOrderByCollectedAtAsc("e1")).thenReturn(Collections.emptyList());
        IcuFlowsheetWindowDTO dto = service.getWindow("e1");
        assertEquals("NO_OBSERVATIONS", dto.getDataStatus());
    }
}
