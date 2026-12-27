package com.hospital.backend.model.cdss;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "cdss_escalations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CdssEscalationRecord {

    @Id
    private String id;

    @Indexed
    private String alertId;
    private String patientId;
    private int escalationLevel;
    private String escalatedToTarget;
    private String escalatedByUserId;
    private String reason;
    private Instant escalatedAt;
    private String advisoryNotice;
}
