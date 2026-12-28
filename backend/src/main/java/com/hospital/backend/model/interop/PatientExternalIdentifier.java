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

@Document(collection = "interop_patient_identifiers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "interop_pat_id_sys_val_uq", def = "{'identifierSystem': 1, 'identifierValue': 1}", unique = true),
        @CompoundIndex(name = "interop_pat_id_pat_idx", def = "{'patientId': 1, 'active': 1}")
})
public class PatientExternalIdentifier {

    @Id
    private String id;

    private String patientId;

    private String identifierSystem;

    private String identifierValue;

    private String identifierType; // MRN, NIC, PASSPORT, NATIONAL_HEALTH_ID

    private String assigningAuthority;

    private String sourceOrganizationId;

    @Builder.Default
    private boolean active = true;

    private String recordedByUserId;

    private Instant recordedAt;
}
