package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.ManualLocationReport;
import com.hospital.backend.repository.transport.ManualLocationReportRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ManualLocationReportServiceTest {
    @Mock
    private ManualLocationReportRepository reportRepository;

    @InjectMocks
    private ManualLocationReportService service;

    @Test
    void marksOutOfOrderLocationAsStaleAndManualNotLive() {
        ManualLocationReport latest = new ManualLocationReport();
        latest.setObservedAtUtc(Instant.parse("2026-12-08T10:00:00Z"));
        when(reportRepository.findTopByDispatchNumberOrderByObservedAtUtcDesc("DISP-1"))
            .thenReturn(Optional.of(latest));
        when(reportRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        ManualLocationReport older = new ManualLocationReport();
        older.setDispatchNumber("DISP-1");
        older.setSource("LIVE_GPS");
        older.setObservedAtUtc(Instant.parse("2026-12-08T09:00:00Z"));

        ManualLocationReport saved = service.recordLocation(older);
        assertEquals("MANUAL_NOT_LIVE", saved.getSource());
        assertTrue(saved.isStale());
    }
}
