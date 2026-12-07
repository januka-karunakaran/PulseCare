package com.hospital.backend.service.impl;

import com.hospital.backend.model.RadiologyChargeRecord;
import com.hospital.backend.repository.RadiologyChargeRepository;
import com.hospital.backend.service.RadiologyBillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RadiologyBillingServiceImpl implements RadiologyBillingService {

    private final RadiologyChargeRepository repository;

    @Override
    @Transactional
    public RadiologyChargeRecord captureCharge(String orderId, String patientId, String sourceEventKey,
                                               String billingCode, BigDecimal amount, String currency, String actorId) {
        var existing = repository.findBySourceEventKey(sourceEventKey);
        if (existing.isPresent()) {
            return existing.get();
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Charge amount must be non-negative");
        }
        return repository.save(RadiologyChargeRecord.builder()
                .orderId(orderId)
                .patientId(patientId)
                .sourceEventKey(sourceEventKey)
                .billingCode(billingCode)
                .amount(amount)
                .currency(currency != null ? currency : "LKR")
                .status("PENDING")
                .createdBy(actorId)
                .createdAt(Instant.now())
                .build());
    }
}
