package com.hospital.backend.service;

import com.hospital.backend.model.IcuLineDrainEvent;
import com.hospital.backend.repository.IcuLineDrainRepository;
import com.hospital.backend.service.impl.IcuLineDrainServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IcuLineDrainServiceTest {

    @Mock
    private IcuLineDrainRepository repository;

    @InjectMocks
    private IcuLineDrainServiceImpl service;

    @Test
    void recordEvent_persistsActorAndTimestamp() {
        when(repository.save(any(IcuLineDrainEvent.class))).thenAnswer(inv -> inv.getArgument(0));
        IcuLineDrainEvent ev = service.recordEvent("e1", "CENTRAL_LINE", "CLEAN", "PLACED", "doc1");
        assertEquals("doc1", ev.getDocumentedBy());
        assertNotNull(ev.getOccurredAt());
    }
}
