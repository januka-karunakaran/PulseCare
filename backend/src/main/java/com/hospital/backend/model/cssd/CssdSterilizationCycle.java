package com.hospital.backend.model.cssd;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "cssd_sterilization_cycles")
public class CssdSterilizationCycle {
    @Id
    private String id;
    @Indexed(unique = true)
    private String cycleCode;
    private String equipmentId;
    private String protocolRef;
    private String indicatorResultRef;
    @Builder.Default
    private String status = "CYCLE_COMPLETED_PENDING_RELEASE";
    @Builder.Default
    private String sterilizerTelemetryStatus = "NOT_CONFIGURED";
    private Instant completedAtUtc;
}
