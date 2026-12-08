package com.hospital.backend.repository.insurance;

import com.hospital.backend.model.insurance.PayerContractTariff;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface PayerContractTariffRepository extends MongoRepository<PayerContractTariff, String> {
    Optional<PayerContractTariff> findByContractCode(String contractCode);
}
