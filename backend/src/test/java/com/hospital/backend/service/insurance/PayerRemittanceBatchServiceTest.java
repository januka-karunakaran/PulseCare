package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.PayerRemittanceBatch;
import com.hospital.backend.repository.insurance.PayerRemittanceBatchRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PayerRemittanceBatchServiceTest {
    @Mock
    private PayerRemittanceBatchRepository batchRepository;

    @InjectMocks
    private PayerRemittanceBatchService service;

    @Test
    void preventsDuplicateRemittanceBatch() {
        PayerRemittanceBatch existing = new PayerRemittanceBatch();
        existing.setId("BAT-1");
        existing.setIdempotencyKey("rem-idem-1");
        when(batchRepository.findByIdempotencyKey("rem-idem-1")).thenReturn(Optional.of(existing));

        PayerRemittanceBatch req = new PayerRemittanceBatch();
        req.setIdempotencyKey("rem-idem-1");
        assertEquals("BAT-1", service.recordBatch(req).getId());
        verify(batchRepository, never()).save(req);
    }
}
