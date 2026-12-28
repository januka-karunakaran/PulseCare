package com.hospital.backend.model.lis;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "lis_recollection_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "lis_recollect_orig_idx", def = "{'originalSpecimenId': 1}"),
        @CompoundIndex(name = "lis_recollect_patient_idx", def = "{'patientId': 1, 'status': 1}")
})
public class SpecimenRecollectionRequest {

    @Id
    private String id;

    private String originalSpecimenId;

    private String replacementSpecimenId;

    private String labOrderId;

    private String patientId;

    private String status; // PENDING, COMPLETED, CANCELLED

    private String reason;

    private String requestedByUserId;

    private Instant requestedAt;

    private String completedByUserId;

    private Instant completedAt;
}
