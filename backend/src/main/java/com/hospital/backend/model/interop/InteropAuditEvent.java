package com.hospital.backend.model.interop;

import com.hospital.backend.enums.ClinicalAuditAction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "interop_audit_events")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "interop_audit_time_idx", def = "{'occurredAt': -1}")
})
public class InteropAuditEvent {

    @Id
    private String id;

    private ClinicalAuditAction action;

    private String resourceType;

    private String resourceId;

    private String correlationId;

    private String outcome;

    private String actorUserId;

    private String summary;

    private Instant occurredAt;
}
