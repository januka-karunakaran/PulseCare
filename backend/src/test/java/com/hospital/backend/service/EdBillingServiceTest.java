package com.hospital.backend.service;

import com.hospital.backend.model.EdChargeRecord;
import com.hospital.backend.repository.EdChargeRepository;
import com.hospital.backend.service.impl.EdBillingServiceImpl;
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
class EdBillingServiceTest {

    @Mock
    private EdChargeRepository repository;

    @InjectMocks
    private EdBillingServiceImpl service;

    @Test
    void captureCharge_idempotentOnSourceEventKey() {
        EdChargeRecord existing = EdChargeRecord.builder().id("chg1").amount(new BigDecimal("500.00")).build();
        when(repository.findBySourceEventKey("src-1")).thenReturn(Optional.of(existing));
        EdChargeRecord res = service.captureCharge("v1", "p1", "src-1", "ED-CONSULT", new BigDecimal("500.00"), "LKR", "fin1");
        assertEquals("chg1", res.getId());
        verify(repository, never()).save(any());
    }
}
