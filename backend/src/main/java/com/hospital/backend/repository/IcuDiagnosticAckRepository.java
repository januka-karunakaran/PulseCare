package com.hospital.backend.repository;

import com.hospital.backend.model.IcuDiagnosticAck;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface IcuDiagnosticAckRepository extends MongoRepository<IcuDiagnosticAck, String> {
    Optional<IcuDiagnosticAck> findByLabResultId(String labResultId);
}
