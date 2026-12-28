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

@Document(collection = "lis_reference_ranges")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "lis_ref_range_lookup_idx", def = "{'testCode': 1, 'governanceStatus': 1, 'rangeVersion': -1}")
})
public class LabReferenceRange {

    @Id
    private String id;

    private String testCode;

    private Integer rangeVersion;

    private LisRuleGovernanceStatus governanceStatus;

    private String sex; // ALL, MALE, FEMALE, OTHER

    private Integer ageMinDays;

    private Integer ageMaxDays;

    private String specimenType;

    private String method;

    private String unit;

    private Double lowNormal;

    private Double highNormal;

    private String displayText;

    private String createdByUserId;

    private String approvedByUserId;

    private Instant approvedAt;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;
}
