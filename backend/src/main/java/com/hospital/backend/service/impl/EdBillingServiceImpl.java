package com.hospital.backend.service.impl;

import com.hospital.backend.model.EdChargeRecord;
import com.hospital.backend.repository.EdChargeRepository;
import com.hospital.backend.service.EdBillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class EdBillingServiceImpl implements EdBillingService {

    private final EdChargeRepository repository;

    @Override
    @Transactional
    public EdChargeRecord captureCharge(String visitId, String patientId, String sourceEventKey,
                                        String tariffCode, BigDecimal amount, String currency, String actorId) {
        var existing = repository.findBySourceEventKey(sourceEventKey);
        if (existing.isPresent()) {
            return existing.get();
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Charge amount must be non-negative");
        }
        return repository.save(EdChargeRecord.builder()
                .visitId(visitId)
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
