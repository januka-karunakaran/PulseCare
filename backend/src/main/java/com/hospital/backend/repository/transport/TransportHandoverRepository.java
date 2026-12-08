package com.hospital.backend.repository.transport;

import com.hospital.backend.model.transport.TransportHandoverRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface TransportHandoverRepository extends MongoRepository<TransportHandoverRecord, String> {
    Optional<TransportHandoverRecord> findByDispatchNumber(String dispatchNumber);
}
