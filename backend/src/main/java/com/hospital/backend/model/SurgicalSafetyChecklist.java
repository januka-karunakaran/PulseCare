package com.hospital.backend.model;

import com.hospital.backend.enums.SurgicalSafetyPhase;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "surgical_safety_checklists")
@CompoundIndex(name = "idx_safety_checklist_case_phase_unique", def = "{'caseId': 1, 'phase': 1}", unique = true)
public class SurgicalSafetyChecklist {
    @Id
    private String id;
    private String caseId;
    private SurgicalSafetyPhase phase;
    private String templateVersion;
    private List<String> acknowledgedItems;
    private boolean completed;
    private String signedBy;
    private Instant signedAt;
    private String emergencyOverrideReason;
    private String emergencyOverrideBy;
}
