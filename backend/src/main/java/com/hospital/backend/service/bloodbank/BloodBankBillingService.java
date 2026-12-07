package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodBankChargeRecord;
import com.hospital.backend.repository.bloodbank.BloodBankChargeRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BloodBankBillingService {
    private final BloodBankChargeRecordRepository chargeRepository;

    public BloodBankChargeRecord postCharge(BloodBankChargeRecord record) {
        if (record.getIdempotencyKey() != null) {
            var existing = chargeRepository.findByIdempotencyKey(record.getIdempotencyKey());
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        record.setStatus("POSTED");
        return chargeRepository.save(record);
    }
}
