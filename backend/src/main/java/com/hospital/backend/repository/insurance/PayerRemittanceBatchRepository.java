package com.hospital.backend.repository.insurance;

import com.hospital.backend.model.insurance.PayerRemittanceBatch;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface PayerRemittanceBatchRepository extends MongoRepository<PayerRemittanceBatch, String> {
    Optional<PayerRemittanceBatch> findByIdempotencyKey(String idempotencyKey);
}
