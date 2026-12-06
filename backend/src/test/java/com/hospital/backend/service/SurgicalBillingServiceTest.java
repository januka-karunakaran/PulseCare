package com.hospital.backend.service;

import com.hospital.backend.model.SurgicalChargeRecord;
import com.hospital.backend.repository.SurgicalChargeRepository;
import com.hospital.backend.service.impl.SurgicalBillingServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SurgicalBillingServiceTest {

    @Mock
    private SurgicalChargeRepository repository;

    @InjectMocks
    private SurgicalBillingServiceImpl service;

    @Test
    void captureCharge_idempotentOnSourceEventKey() {
        SurgicalChargeRecord existing = SurgicalChargeRecord.builder().id("chg1").amount(new BigDecimal("1500.00")).build();
        when(repository.findBySourceEventKey("src-1")).thenReturn(Optional.of(existing));

        SurgicalChargeRecord res = service.captureCharge("c1", "p1", "src-1", "OR-BASE", new BigDecimal("1500.00"), "LKR", "fin1");
        assertEquals("chg1", res.getId());
        verify(repository, never()).save(any());
    }
}
