package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransportChargeRecord;
import com.hospital.backend.repository.transport.TransportChargeRecordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransportBillingServiceTest {
    @Mock
    private TransportChargeRecordRepository chargeRepository;

    @InjectMocks
    private TransportBillingService service;

    @Test
    void preventsDuplicateChargeWithIdempotencyKey() {
        TransportChargeRecord existing = new TransportChargeRecord();
        existing.setId("TCHG-1");
        existing.setAmount(new BigDecimal("75.00"));
        existing.setIdempotencyKey("tr-idem-1");
        when(chargeRepository.findByIdempotencyKey("tr-idem-1")).thenReturn(Optional.of(existing));

        TransportChargeRecord req = new TransportChargeRecord();
        req.setIdempotencyKey("tr-idem-1");
        TransportChargeRecord res = service.postCharge(req);
        assertEquals("TCHG-1", res.getId());
        verify(chargeRepository, never()).save(req);
    }
}
