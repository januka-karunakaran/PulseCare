package com.hospital.backend.service;

import com.hospital.backend.model.RadiologyChargeRecord;
import com.hospital.backend.repository.RadiologyChargeRepository;
import com.hospital.backend.service.impl.RadiologyBillingServiceImpl;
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
class RadiologyBillingServiceTest {

    @Mock
    private RadiologyChargeRepository repository;

    @InjectMocks
    private RadiologyBillingServiceImpl service;

    @Test
    void captureCharge_idempotentOnSourceEventKey() {
        RadiologyChargeRecord existing = RadiologyChargeRecord.builder().id("chg1").amount(new BigDecimal("1200.00")).build();
        when(repository.findBySourceEventKey("src-1")).thenReturn(Optional.of(existing));
        RadiologyChargeRecord res = service.captureCharge("o1", "p1", "src-1", "RAD-CT", new BigDecimal("1200.00"), "LKR", "fin1");
        assertEquals("chg1", res.getId());
        verify(repository, never()).save(any());
    }
}
