package com.hospital.backend.service;

import com.hospital.backend.model.SurgicalCountRecord;
import com.hospital.backend.repository.SurgicalCountRepository;
import com.hospital.backend.service.impl.SurgicalCountServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SurgicalCountServiceTest {

    @Mock
    private SurgicalCountRepository repository;

    @InjectMocks
    private SurgicalCountServiceImpl service;

    @Test
    void recordCount_flagsDiscrepancyWhenExpectedNotEqualActual() {
        when(repository.save(any(SurgicalCountRecord.class))).thenAnswer(inv -> inv.getArgument(0));
        SurgicalCountRecord rec = service.recordCount("c1", "CLOSING", "SPONGE", 10, 9, "nurse2", "nurse1");
        assertTrue(rec.isDiscrepancy());
        assertFalse(rec.isResolved());
    }
}
