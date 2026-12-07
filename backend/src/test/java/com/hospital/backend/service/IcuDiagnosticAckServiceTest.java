package com.hospital.backend.service;

import com.hospital.backend.model.IcuDiagnosticAck;
import com.hospital.backend.repository.IcuDiagnosticAckRepository;
import com.hospital.backend.service.impl.IcuDiagnosticAckServiceImpl;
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
class IcuDiagnosticAckServiceTest {

    @Mock
    private IcuDiagnosticAckRepository repository;

    @InjectMocks
    private IcuDiagnosticAckServiceImpl service;

    @Test
    void acknowledgeResult_idempotentOnLabResultId() {
        IcuDiagnosticAck existing = IcuDiagnosticAck.builder().id("a1").build();
        when(repository.findByLabResultId("lab1")).thenReturn(Optional.of(existing));
        IcuDiagnosticAck res = service.acknowledgeResult("e1", "lab1", "doc1");
        assertEquals("a1", res.getId());
        verify(repository, never()).save(any());
    }
}
