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
@Document(collection = "patient_profile_change_requests")
public class PatientProfileChangeRequest {
    @Id
    private String id;
    @Indexed
    private String patientId;
    private String fieldName;
    private String requestedValue;
    @Builder.Default
    private String status = "PENDING_STAFF_REVIEW";
    private String reviewedByStaffId;
    private Instant createdAt;
    private Instant reviewedAt;
}
