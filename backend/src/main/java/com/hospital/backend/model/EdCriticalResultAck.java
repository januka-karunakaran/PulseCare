package com.hospital.backend.model;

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
@Document(collection = "ed_critical_result_acks")
public class EdCriticalResultAck {
    @Id
    private String id;
    @Indexed
    private String visitId;
    @Indexed(unique = true)
    private String resultId;
    private String policyVersion;
    private String acknowledgedBy;
    private Instant acknowledgedAt;
    private String escalationReason;
}
