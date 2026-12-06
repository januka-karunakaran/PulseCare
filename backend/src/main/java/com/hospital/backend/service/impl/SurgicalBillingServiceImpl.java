package com.hospital.backend.service.impl;

import com.hospital.backend.model.SurgicalChargeRecord;
import com.hospital.backend.repository.SurgicalChargeRepository;
import com.hospital.backend.service.SurgicalBillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SurgicalBillingServiceImpl implements SurgicalBillingService {

    private final SurgicalChargeRepository repository;

    @Override
    @Transactional
    public SurgicalChargeRecord captureCharge(String caseId, String patientId, String sourceEventKey,
                                              String tariffCode, BigDecimal amount, String currency, String actorId) {
        var existing = repository.findBySourceEventKey(sourceEventKey);
        if (existing.isPresent()) {
            return existing.get();
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Charge amount must be non-negative");
        }
        SurgicalChargeRecord charge = SurgicalChargeRecord.builder()
                .caseId(caseId)
                .patientId(patientId)
                .sourceEventKey(sourceEventKey)
                .tariffCode(tariffCode)
                .amount(amount)
                .currency(currency != null ? currency : "LKR")
                .status("PENDING")
                .createdBy(actorId)
                .createdAt(Instant.now())
                .build();
        return repository.save(charge);
    }

    @Override
    public List<SurgicalChargeRecord> getCaseCharges(String caseId) {
        return repository.findByCaseId(caseId);
    }
}
