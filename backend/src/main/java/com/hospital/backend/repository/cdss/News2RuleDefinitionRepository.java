package com.hospital.backend.repository.cdss;

import com.hospital.backend.enums.cdss.CdssRuleStatus;
import com.hospital.backend.model.cdss.News2RuleDefinition;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface News2RuleDefinitionRepository extends MongoRepository<News2RuleDefinition, String> {
    Optional<News2RuleDefinition> findByRuleVersion(String ruleVersion);
    Optional<News2RuleDefinition> findFirstByStatusOrderByApprovedAtDesc(CdssRuleStatus status);
}
