package com.hospital.backend.model.interop;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "interop_consent_decisions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "interop_consent_pat_idx", def = "{'patientId': 1, 'evaluatedAt': -1}")
})
public class InteropConsentDecision {

    @Id
    private String id;

    private String patientId;

    private String purpose;

    private String targetOrganizationId;

    private boolean permitted;

    private String basis; // ACTIVE_EHR_SHARING_DIRECTIVE, NO_ACTIVE_DIRECTIVE

    private String evaluatedByUserId;

    private Instant evaluatedAt;
}
