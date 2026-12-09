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
@Document(collection = "portal_message_threads")
public class PortalMessageThread {
    @Id
    private String id;
    @Indexed
    private String patientId;
    private String facilityId;
    private String department;
    private String subject;
    @Builder.Default
    private String status = "OPEN";
    private Instant createdAt;
}
