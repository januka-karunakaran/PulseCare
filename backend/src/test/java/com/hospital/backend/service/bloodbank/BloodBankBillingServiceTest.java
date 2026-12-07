package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodBankChargeRecord;
import com.hospital.backend.repository.bloodbank.BloodBankChargeRecordRepository;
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
class BloodBankBillingServiceTest {
    @Mock
    private BloodBankChargeRecordRepository chargeRepository;

    @InjectMocks
    private BloodBankBillingService service;

    @Test
    void preventsDuplicateChargeWithIdempotencyKey() {
        BloodBankChargeRecord existing = new BloodBankChargeRecord();
        existing.setId("CHG-1");
        existing.setAmount(new BigDecimal("150.00"));
        existing.setIdempotencyKey("chg-idem-1");
        when(chargeRepository.findByIdempotencyKey("chg-idem-1")).thenReturn(Optional.of(existing));

        BloodBankChargeRecord req = new BloodBankChargeRecord();
        req.setIdempotencyKey("chg-idem-1");
        BloodBankChargeRecord res = service.postCharge(req);
        assertEquals("CHG-1", res.getId());
        verify(chargeRepository, never()).save(req);
    }
}
