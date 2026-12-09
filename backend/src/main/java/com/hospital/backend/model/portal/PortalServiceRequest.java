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
@Document(collection = "portal_service_requests")
public class PortalServiceRequest {
    @Id
    private String id;
    @Indexed
    private String patientId;
    private String requestType;
    private String details;
    @Builder.Default
    private String status = "PENDING_HUMAN_APPROVAL";
    private Instant createdAt;
}
