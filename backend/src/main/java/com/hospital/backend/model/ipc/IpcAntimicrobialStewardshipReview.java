package com.hospital.backend.model.ipc;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "ipc_ams_reviews")
public class IpcAntimicrobialStewardshipReview {
    @Id
    private String id;
    private String patientId;
    private String medicationOrderRef;
    private String microbiologyResultRef;
    private String reviewerClinicianId;
    private String humanFindings;
    @Builder.Default
    private boolean autoPrescriptionModified = false;
    private Instant reviewedAtUtc;
}
