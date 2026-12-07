package com.hospital.backend.service;

import com.hospital.backend.model.EdMarRecord;
import com.hospital.backend.repository.EdMarRepository;
import com.hospital.backend.service.impl.EdMarServiceImpl;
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
class EdMarServiceTest {

    @Mock
    private EdMarRepository repository;

    @InjectMocks
    private EdMarServiceImpl service;

    @Test
    void recordAdministration_idempotentOnKey() {
        EdMarRecord existing = EdMarRecord.builder().id("m1").build();
        when(repository.findByIdempotencyKey("k1")).thenReturn(Optional.of(existing));
        EdMarRecord res = service.recordAdministration("v1", "o1", "p1", "ADMINISTERED", "k1", "nurse1");
        assertEquals("m1", res.getId());
        verify(repository, never()).save(any());
    }
}
