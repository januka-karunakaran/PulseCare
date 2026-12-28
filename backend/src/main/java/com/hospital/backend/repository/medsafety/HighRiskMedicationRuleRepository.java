package com.hospital.backend.repository.medsafety;

import com.hospital.backend.model.medsafety.HighRiskMedicationRule;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HighRiskMedicationRuleRepository extends MongoRepository<HighRiskMedicationRule, String> {
    List<HighRiskMedicationRule> findByGenericNameNormalizedAndActiveTrueAndClinicallyApprovedTrue(String genericNameNormalized);
}
