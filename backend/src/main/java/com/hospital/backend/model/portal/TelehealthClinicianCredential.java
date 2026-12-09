package com.hospital.backend.model.portal;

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
@Document(collection = "telehealth_clinician_credentials")
public class TelehealthClinicianCredential {
    @Id
    private String id;
    @Indexed(unique = true)
    private String clinicianId;
    private String registrationBody;
    private String registrationNumber;
    @Builder.Default
    private String verificationStatus = "NOT_VERIFIED";
    private String verifiedByAdminId;
    private Instant verifiedAt;
}
