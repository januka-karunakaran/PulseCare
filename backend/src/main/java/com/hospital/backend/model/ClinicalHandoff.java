package com.hospital.backend.model;

import com.hospital.backend.enums.HandoffStatus;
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

@Document(collection = "clinical_handoffs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "handoff_patient_idx", def = "{'patientId': 1, 'createdAt': -1}"),
        @CompoundIndex(name = "handoff_recipient_status_idx", def = "{'toUserId': 1, 'status': 1}")
})
public class ClinicalHandoff {

    @Id
    private String id;

    private String patientId;

    private String admissionId;

    private String department;

    private String fromUserId;

    private String fromUserName;

    private String toUserId;

    private String toUserName;

    // SBAR Fields
    private String situation;

    private String background;

    private String assessment;

    private String recommendation;

    @Builder.Default
    private HandoffStatus status = HandoffStatus.SUBMITTED;

    private Instant acknowledgedAt;

    private String acknowledgmentNotes;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;
}
