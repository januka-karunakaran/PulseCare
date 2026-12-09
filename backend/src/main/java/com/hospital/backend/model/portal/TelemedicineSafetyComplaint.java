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
@Document(collection = "telemedicine_safety_complaints")
public class TelemedicineSafetyComplaint {
    @Id
    private String id;
    @Indexed
    private String patientId;
    private String appointmentId;
    private String category;
    private String description;
    @Builder.Default
    private String status = "OPEN_FOR_STAFF_REVIEW";
    private Instant createdAt;
}
