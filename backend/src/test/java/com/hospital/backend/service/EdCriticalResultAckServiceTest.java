package com.hospital.backend.service;

import com.hospital.backend.model.EdCriticalResultAck;
import com.hospital.backend.repository.EdCriticalResultAckRepository;
import com.hospital.backend.service.impl.EdCriticalResultAckServiceImpl;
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
class EdCriticalResultAckServiceTest {

    @Mock
    private EdCriticalResultAckRepository repository;

    @InjectMocks
    private EdCriticalResultAckServiceImpl service;

    @Test
    void acknowledge_idempotentOnResultId() {
        EdCriticalResultAck existing = EdCriticalResultAck.builder().id("ack1").resultId("res1").build();
        when(repository.findByResultId("res1")).thenReturn(Optional.of(existing));
        EdCriticalResultAck res = service.acknowledge("v1", "res1", "v1", "critical", "doc1");
        assertEquals("ack1", res.getId());
        verify(repository, never()).save(any());
    }
}
