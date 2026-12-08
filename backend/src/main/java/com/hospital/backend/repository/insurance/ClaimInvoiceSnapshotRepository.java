package com.hospital.backend.repository.insurance;

import com.hospital.backend.model.insurance.ClaimInvoiceSnapshot;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ClaimInvoiceSnapshotRepository extends MongoRepository<ClaimInvoiceSnapshot, String> {
}
