package com.hospital.backend.service;

import com.hospital.backend.model.IcuChargeRecord;
import com.hospital.backend.repository.IcuChargeRepository;
import com.hospital.backend.service.impl.IcuBillingServiceImpl;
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
class IcuBillingServiceTest {

    @Mock
    private IcuChargeRepository repository;

    @InjectMocks
    private IcuBillingServiceImpl service;

    @Test
    void captureCharge_idempotentOnSourceEventKey() {
        IcuChargeRecord existing = IcuChargeRecord.builder().id("chg1").amount(new BigDecimal("2500.00")).build();
        when(repository.findBySourceEventKey("src-1")).thenReturn(Optional.of(existing));
        IcuChargeRecord res = service.captureCharge("e1", "p1", "src-1", "ICU-DAY", new BigDecimal("2500.00"), "LKR", "fin1");
        assertEquals("chg1", res.getId());
        verify(repository, never()).save(any());
    }
}
