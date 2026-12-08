package com.hospital.backend.repository.insurance;

import com.hospital.backend.model.insurance.InsuranceBenefitPlan;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface InsuranceBenefitPlanRepository extends MongoRepository<InsuranceBenefitPlan, String> {
    Optional<InsuranceBenefitPlan> findByPlanCode(String planCode);
}
