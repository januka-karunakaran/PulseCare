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
@Document(collection = "icu_dispositions")
public class IcuDisposition {
    @Id
    private String id;
    @Indexed(unique = true)
    private String encounterId;
    private String dispositionType; // STEP_DOWN_WARD, TRANSFER_ED, DISCHARGE
    private String destinationRefId;
    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;
    private String approvedByClinicianId;
    private Instant approvedAt;
}
