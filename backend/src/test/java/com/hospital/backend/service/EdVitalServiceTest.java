package com.hospital.backend.service;

import com.hospital.backend.model.EdVitalObservation;
import com.hospital.backend.repository.EdVitalRepository;
import com.hospital.backend.service.impl.EdVitalServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EdVitalServiceTest {

    @Mock
    private EdVitalRepository repository;

    @InjectMocks
    private EdVitalServiceImpl service;

    @Test
    void recordManualVital_setsManualNotLiveSource() {
        when(repository.save(any(EdVitalObservation.class))).thenAnswer(inv -> inv.getArgument(0));
        EdVitalObservation obs = service.recordManualVital("v1", "BP", "120/80", "mmHg", Instant.now(), "nurse1");
        assertEquals("MANUAL_NOT_LIVE", obs.getDataSource());
    }
}
