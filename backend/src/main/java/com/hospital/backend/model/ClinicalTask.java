package com.hospital.backend.model;

import com.hospital.backend.enums.ClinicalTaskPriority;
import com.hospital.backend.enums.ClinicalTaskStatus;
import com.hospital.backend.enums.StaffRole;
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

@Document(collection = "clinical_tasks")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "ctask_patient_status_idx", def = "{'patientId': 1, 'status': 1}"),
        @CompoundIndex(name = "ctask_role_status_due_idx", def = "{'assignedRole': 1, 'status': 1, 'dueAt': 1}"),
        @CompoundIndex(name = "ctask_assignee_status_idx", def = "{'assignedToUserId': 1, 'status': 1}")
})
public class ClinicalTask {

    @Id
    private String id;

    private String patientId;

    private String admissionId;

    private String encounterId;

    private String title;

    private String description;

    private String department;

    private StaffRole assignedRole;

    private String assignedToUserId;

    private String assignedToName;

    @Builder.Default
    private ClinicalTaskPriority priority = ClinicalTaskPriority.MEDIUM;

    @Builder.Default
    private ClinicalTaskStatus status = ClinicalTaskStatus.PENDING;

    private Instant dueAt;

    private Instant completedAt;

    private String completedByUserId;

    private String completionNotes;

    private String createdByUserId;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;
}
