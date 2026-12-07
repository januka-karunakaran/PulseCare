package com.hospital.backend.repository;

import com.hospital.backend.model.IcuDisposition;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface IcuDispositionRepository extends MongoRepository<IcuDisposition, String> {
    Optional<IcuDisposition> findByIdempotencyKey(String idempotencyKey);
}
