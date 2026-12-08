package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransportChargeRecord;
import com.hospital.backend.repository.transport.TransportChargeRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransportBillingService {
    private final TransportChargeRecordRepository chargeRepository;

    public TransportChargeRecord postCharge(TransportChargeRecord record) {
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
