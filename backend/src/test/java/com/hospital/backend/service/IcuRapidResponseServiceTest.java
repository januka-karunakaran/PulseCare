package com.hospital.backend.service;

import com.hospital.backend.model.IcuRapidResponseEvent;
import com.hospital.backend.repository.IcuRapidResponseRepository;
import com.hospital.backend.service.impl.IcuRapidResponseServiceImpl;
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
class IcuRapidResponseServiceTest {

    @Mock
    private IcuRapidResponseRepository repository;

    @InjectMocks
    private IcuRapidResponseServiceImpl service;

    @Test
    void acknowledge_setsAcknowledgedBy() {
        IcuRapidResponseEvent ev = IcuRapidResponseEvent.builder().id("r1").acknowledged(false).build();
        when(repository.findById("r1")).thenReturn(Optional.of(ev));
        when(repository.save(any(IcuRapidResponseEvent.class))).thenAnswer(inv -> inv.getArgument(0));
        IcuRapidResponseEvent res = service.acknowledge("r1", "doc1");
        assertTrue(res.isAcknowledged());
        assertEquals("doc1", res.getAcknowledgedBy());
    }
}
