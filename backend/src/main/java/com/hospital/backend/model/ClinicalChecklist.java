package com.hospital.backend.model;

import com.hospital.backend.enums.ChecklistType;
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
import java.util.ArrayList;
import java.util.List;

@Document(collection = "clinical_checklists")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "checklist_patient_type_idx", def = "{'patientId': 1, 'checklistType': 1}")
})
public class ClinicalChecklist {

    @Id
    private String id;

    private String patientId;

    private String admissionId;

    private ChecklistType checklistType;

    @Builder.Default
    private List<ChecklistItem> items = new ArrayList<>();

    @Builder.Default
    private boolean completed = false;

    private String completedByUserId;

    private Instant completedAt;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ChecklistItem {
        private String code;
        private String label;
        private boolean checked;
        private String checkedByUserId;
        private Instant checkedAt;
    }
}
