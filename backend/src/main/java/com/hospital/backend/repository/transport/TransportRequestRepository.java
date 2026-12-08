package com.hospital.backend.repository.transport;

import com.hospital.backend.model.transport.TransportRequest;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface TransportRequestRepository extends MongoRepository<TransportRequest, String> {
    Optional<TransportRequest> findByIdempotencyKey(String idempotencyKey);
    List<TransportRequest> findByPatientId(String patientId);
}
