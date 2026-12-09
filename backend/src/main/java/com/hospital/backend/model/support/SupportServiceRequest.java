package com.hospital.backend.model.support;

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
@Document(collection = "support_service_requests")
public class SupportServiceRequest {
    @Id
    private String id;
    private String facilityId;
    private String category;
    private String priority;
    @Builder.Default
    private String status = "OPEN";
    private Instant createdAtUtc;
}
