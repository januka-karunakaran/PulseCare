package com.hospital.backend.service;

import com.hospital.backend.model.IcuInfusionRecord;
import com.hospital.backend.repository.IcuInfusionRepository;
import com.hospital.backend.service.impl.IcuInfusionServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IcuInfusionServiceTest {

    @Mock
    private IcuInfusionRepository repository;

    @InjectMocks
    private IcuInfusionServiceImpl service;

    @Test
    void recordInfusion_idempotentOnKey() {
        IcuInfusionRecord existing = IcuInfusionRecord.builder().id("inf1").build();
        when(repository.findByIdempotencyKey("k1")).thenReturn(Optional.of(existing));
        IcuInfusionRecord res = service.recordInfusion("e1", "o1", "STARTED", "k1", "nurse1");
        assertEquals("inf1", res.getId());
        verify(repository, never()).save(any());
    }
}
