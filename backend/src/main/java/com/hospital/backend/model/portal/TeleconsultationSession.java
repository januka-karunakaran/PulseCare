package com.hospital.backend.model.portal;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "teleconsultation_sessions")
public class TeleconsultationSession {
    @Id
    private String id;
    @Indexed(unique = true)
    private String appointmentId;
    private String patientId;
    private String clinicianId;
    @Builder.Default
    private String status = "SCHEDULED";
    @Version
    private Long version;
    private Instant updatedAt;
}
