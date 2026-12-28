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

@Document(collection = "lis_result_verifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "lis_res_verif_idx", def = "{'labResultId': 1, 'occurredAt': -1}")
})
public class LabResultVerificationRecord {

    @Id
    private String id;

    private String labResultId;

    private String patientId;

    private String stage; // VERIFIED, AUTHORIZED, RELEASED, AMENDED

    private String actorUserId;

    private String notes;

    private Instant occurredAt;
}
