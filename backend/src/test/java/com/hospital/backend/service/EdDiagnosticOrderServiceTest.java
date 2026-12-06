package com.hospital.backend.service;

import com.hospital.backend.model.EdDiagnosticOrder;
import com.hospital.backend.repository.EdDiagnosticOrderRepository;
import com.hospital.backend.service.impl.EdDiagnosticOrderServiceImpl;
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
class EdDiagnosticOrderServiceTest {

    @Mock
    private EdDiagnosticOrderRepository repository;

    @InjectMocks
    private EdDiagnosticOrderServiceImpl service;

    @Test
    void placeOrder_idempotentOnKey() {
        EdDiagnosticOrder existing = EdDiagnosticOrder.builder().id("o1").build();
        when(repository.findByIdempotencyKey("k1")).thenReturn(Optional.of(existing));
        EdDiagnosticOrder res = service.placeOrder("v1", "p1", "LAB", "CBC", "k1", "doc1");
        assertEquals("o1", res.getId());
        verify(repository, never()).save(any());
    }
}
