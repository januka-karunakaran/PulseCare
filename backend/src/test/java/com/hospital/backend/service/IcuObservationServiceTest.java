package com.hospital.backend.service;

import com.hospital.backend.model.IcuObservation;
import com.hospital.backend.repository.IcuObservationRepository;
import com.hospital.backend.service.impl.IcuObservationServiceImpl;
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
class IcuObservationServiceTest {

    @Mock
    private IcuObservationRepository repository;

    @InjectMocks
    private IcuObservationServiceImpl service;

    @Test
    void recordObservation_setsManualNotLiveSource() {
        when(repository.save(any(IcuObservation.class))).thenAnswer(inv -> inv.getArgument(0));
        IcuObservation obs = service.recordObservation("e1", "p1", "SPO2", "98", "%", Instant.now(), "nurse1");
        assertEquals("MANUAL_NOT_LIVE", obs.getDataSource());
    }
}
