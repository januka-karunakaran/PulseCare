package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.PayerRemittanceBatch;
import com.hospital.backend.repository.insurance.PayerRemittanceBatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PayerRemittanceBatchService {
    private final PayerRemittanceBatchRepository batchRepository;

    public PayerRemittanceBatch recordBatch(PayerRemittanceBatch batch) {
        if (batch.getIdempotencyKey() != null) {
            var existing = batchRepository.findByIdempotencyKey(batch.getIdempotencyKey());
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        return batchRepository.save(batch);
    }
}
