package com.hospital.backend.model.cdss;

import com.hospital.backend.enums.cdss.CdssRuleStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "cdss_rule_definitions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class News2RuleDefinition {

    @Id
    private String id;

    @Indexed(unique = true)
    private String ruleVersion; // e.g. "NEWS2-RCP-2017-v1"

    private String specificationReference;

    private CdssRuleStatus status;

    private int lowMediumThreshold; // e.g. 1..4 (or single param 3)
    private int mediumThreshold;    // e.g. 5..6
    private int highThreshold;      // e.g. >= 7

    private boolean clinicallyApproved;

    private String createdByUserId;
    private Instant createdAt;

    private String approvedByUserId;
    private Instant approvedAt;
    private String approvalNotes;
}
