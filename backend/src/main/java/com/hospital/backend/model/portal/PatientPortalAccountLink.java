package com.hospital.backend.model.portal;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "patient_portal_account_links")
@CompoundIndex(name = "uniq_principal_facility", def = "{'principalId': 1, 'facilityId': 1}", unique = true)
@CompoundIndex(name = "uniq_patient_facility", def = "{'patientId': 1, 'facilityId': 1}", unique = true)
public class PatientPortalAccountLink {
    @Id
    private String id;
    private String principalId;
    private String patientId;
    private String facilityId;
    @Builder.Default
    private String verificationStatus = "PENDING_VERIFICATION";
    private String verifiedByStaffId;
    private String verificationEvidenceRef;
    private Instant verifiedAt;
    private Instant createdAt;
}
