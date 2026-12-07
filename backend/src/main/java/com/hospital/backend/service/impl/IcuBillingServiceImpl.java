package com.hospital.backend.service.impl;

import com.hospital.backend.model.IcuChargeRecord;
import com.hospital.backend.repository.IcuChargeRepository;
import com.hospital.backend.service.IcuBillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class IcuBillingServiceImpl implements IcuBillingService {

    private final IcuChargeRepository repository;

    @Override
    @Transactional
    public IcuChargeRecord captureCharge(String encounterId, String patientId, String sourceEventKey,
                                         String tariffCode, BigDecimal amount, String currency, String actorId) {
        var existing = repository.findBySourceEventKey(sourceEventKey);
        if (existing.isPresent()) {
            return existing.get();
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Charge amount must be non-negative");
        }
        return repository.save(IcuChargeRecord.builder()
                .encounterId(encounterId)
                .patientId(patientId)
                .sourceEventKey(sourceEventKey)
                .tariffCode(tariffCode)
                .amount(amount)
                .currency(currency != null ? currency : "LKR")
                .status("PENDING")
                .createdBy(actorId)
                .createdAt(Instant.now())
                .build());
    }
}
