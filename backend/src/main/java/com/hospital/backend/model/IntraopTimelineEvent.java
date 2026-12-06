package com.hospital.backend.model;

import com.hospital.backend.enums.IntraopEventType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "intraop_timeline_events")
public class IntraopTimelineEvent {
    @Id
    private String id;
    @Indexed
    private String caseId;
    private IntraopEventType eventType;
    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;
    private String actorId;
    private Instant occurredAt;
    private String notes;
    private String correctionOfEventId;
}
