package com.hospital.backend.model.interop;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "interop_mpi_merge_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientIdentityMergeRequest {

    @Id
    private String id;

    private String survivingPatientId;

    private String sourcePatientId;

    private String reason;

    private String status; // PENDING_APPROVAL, APPROVED_MERGED, REJECTED

    private String requestedByUserId;

    private Instant requestedAt;

    private String approvedByUserId;

    private Instant approvedAt;

    @Version
    private Long version;
}
