package com.hospital.backend.repository.interop;

import com.hospital.backend.enums.interop.IntegrationTransactionStatus;
import com.hospital.backend.model.interop.IntegrationTransaction;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface IntegrationTransactionRepository extends MongoRepository<IntegrationTransaction, String> {
    Optional<IntegrationTransaction> findByIdempotencyKey(String idempotencyKey);
    List<IntegrationTransaction> findByStatusOrderByStartedAtDesc(IntegrationTransactionStatus status);
    List<IntegrationTransaction> findTop50ByOrderByStartedAtDesc();
}
