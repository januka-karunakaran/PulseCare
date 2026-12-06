package com.hospital.backend.repository;

import com.hospital.backend.model.EdCriticalResultAck;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface EdCriticalResultAckRepository extends MongoRepository<EdCriticalResultAck, String> {
    Optional<EdCriticalResultAck> findByResultId(String resultId);
}
