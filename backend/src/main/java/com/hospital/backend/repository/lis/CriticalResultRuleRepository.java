package com.hospital.backend.repository.lis;

import com.hospital.backend.enums.lis.LisRuleGovernanceStatus;
import com.hospital.backend.model.lis.CriticalResultRule;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface CriticalResultRuleRepository extends MongoRepository<CriticalResultRule, String> {
    Optional<CriticalResultRule> findFirstByTestCodeAndGovernanceStatusOrderByRuleVersionDesc(
            String testCode,
            LisRuleGovernanceStatus governanceStatus
    );

    List<CriticalResultRule> findByTestCodeOrderByRuleVersionDesc(String testCode);
}
