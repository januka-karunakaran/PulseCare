package com.hospital.backend.model.insurance;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "insurance_followup_tasks")
public class ClaimsFollowupTask {
    @Id
    private String id;
    private String taskType;
    private String claimNumber;
    private String assignedTo;
    private Instant slaDueUtc;
    private String status = "OPEN";
}
