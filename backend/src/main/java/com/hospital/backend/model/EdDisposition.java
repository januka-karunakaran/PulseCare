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
@Document(collection = "ed_dispositions")
public class EdDisposition {
    @Id
    private String id;
    @Indexed(unique = true)
    private String visitId;
    private String dispositionType; // DISCHARGE, ADMIT_WARD, TRANSFER_OR, TRANSFER_EXTERNAL
    private String targetRefId;
    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;
    private String approvedByClinicianId;
    private Instant approvedAt;
}
