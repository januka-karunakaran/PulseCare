package com.hospital.backend.repository.insurance;

import com.hospital.backend.model.insurance.InsurancePayer;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface InsurancePayerRepository extends MongoRepository<InsurancePayer, String> {
    Optional<InsurancePayer> findByPayerCode(String payerCode);
}
