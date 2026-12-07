package com.hospital.backend.service;

import com.hospital.backend.model.IcuDisposition;
import com.hospital.backend.repository.IcuDispositionRepository;
import com.hospital.backend.service.impl.IcuDispositionServiceImpl;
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
class IcuDispositionServiceTest {

    @Mock
    private IcuDispositionRepository repository;

    @InjectMocks
    private IcuDispositionServiceImpl service;

    @Test
    void approveTransferOrDischarge_idempotentOnKey() {
        IcuDisposition existing = IcuDisposition.builder().id("d1").build();
        when(repository.findByIdempotencyKey("k1")).thenReturn(Optional.of(existing));
        IcuDisposition res = service.approveTransferOrDischarge("e1", "STEP_DOWN_WARD", "W-1", "k1", "doc1");
        assertEquals("d1", res.getId());
        verify(repository, never()).save(any());
    }
}
