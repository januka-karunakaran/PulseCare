package com.hospital.backend.service;

import com.hospital.backend.model.AnesthesiaRecord;
import com.hospital.backend.repository.AnesthesiaRecordRepository;
import com.hospital.backend.service.impl.AnesthesiaRecordServiceImpl;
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
class AnesthesiaRecordServiceTest {

    @Mock
    private AnesthesiaRecordRepository repository;

    @InjectMocks
    private AnesthesiaRecordServiceImpl service;

    @Test
    void recordManualEntry_rejectsInvalidChronology() {
        assertThrows(IllegalArgumentException.class, () -> service.recordManualEntry(
                "c1", "GENERAL", Instant.parse("2026-12-10T10:00:00Z"),
                Instant.parse("2026-12-10T09:00:00Z"), "notes", "doc1"));
    }

    @Test
    void recordManualEntry_setsManualNotLiveSource() {
        when(repository.save(any(AnesthesiaRecord.class))).thenAnswer(inv -> inv.getArgument(0));
        AnesthesiaRecord rec = service.recordManualEntry("c1", "SPINAL", Instant.now(), null, "ok", "doc1");
        assertEquals("MANUAL_NOT_LIVE", rec.getDataSource());
    }
}
