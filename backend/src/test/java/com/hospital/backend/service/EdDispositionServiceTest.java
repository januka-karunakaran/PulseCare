package com.hospital.backend.service;

import com.hospital.backend.model.EdDisposition;
import com.hospital.backend.repository.EdDispositionRepository;
import com.hospital.backend.service.impl.EdDispositionServiceImpl;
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
class EdDispositionServiceTest {

    @Mock
    private EdDispositionRepository repository;

    @InjectMocks
    private EdDispositionServiceImpl service;

    @Test
    void approveDisposition_idempotentOnKey() {
        EdDisposition existing = EdDisposition.builder().id("d1").build();
        when(repository.findByIdempotencyKey("k1")).thenReturn(Optional.of(existing));
        EdDisposition res = service.approveDisposition("v1", "ADMIT_WARD", "WARD-1", "k1", "doc1");
        assertEquals("d1", res.getId());
        verify(repository, never()).save(any());
    }
}
