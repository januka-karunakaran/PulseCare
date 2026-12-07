package com.hospital.backend.repository;

import com.hospital.backend.model.EdDepartureException;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EdDepartureExceptionRepository extends MongoRepository<EdDepartureException, String> {
}
