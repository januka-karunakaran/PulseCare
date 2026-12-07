package com.hospital.backend.service;

import com.hospital.backend.model.RadiologyCriticalFinding;
import com.hospital.backend.repository.RadiologyCriticalFindingRepository;
import com.hospital.backend.service.impl.RadiologyCriticalFindingServiceImpl;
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
class RadiologyCriticalFindingServiceTest {

    @Mock
    private RadiologyCriticalFindingRepository repository;

    @InjectMocks
    private RadiologyCriticalFindingServiceImpl service;

    @Test
    void acknowledge_setsAcknowledgedBy() {
        RadiologyCriticalFinding cf = RadiologyCriticalFinding.builder().id("cf1").reportId("r1").acknowledged(false).build();
        when(repository.findByReportId("r1")).thenReturn(Optional.of(cf));
        when(repository.save(any(RadiologyCriticalFinding.class))).thenAnswer(inv -> inv.getArgument(0));
        RadiologyCriticalFinding res = service.acknowledge("r1", "doc1");
        assertTrue(res.isAcknowledged());
        assertEquals("doc1", res.getAcknowledgedBy());
    }
}
