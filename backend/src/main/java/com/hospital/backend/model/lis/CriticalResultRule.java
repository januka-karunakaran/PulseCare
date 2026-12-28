package com.hospital.backend.model.lis;

import com.hospital.backend.enums.lis.LisRuleGovernanceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "lis_critical_rules")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "lis_crit_rule_lookup_idx", def = "{'testCode': 1, 'governanceStatus': 1, 'ruleVersion': -1}")
})
public class CriticalResultRule {

    @Id
    private String id;

    private String testCode;

    private Integer ruleVersion;

    private LisRuleGovernanceStatus governanceStatus;

    private String unit;

    private Double criticalLow;

    private Double criticalHigh;

    private String criticalTextMatch;

    private String governanceReference;

    private String createdByUserId;

    private String approvedByUserId;

    private Instant approvedAt;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;
}
