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
@Document(collection = "portal_contact_preferences")
public class PortalContactPreference {
    @Id
    private String id;
    @Indexed(unique = true)
    private String patientId;
    @Builder.Default
    private boolean emailVerified = false;
    @Builder.Default
    private boolean phoneVerified = false;
    @Builder.Default
    private boolean operationalAlertsEnabled = true;
    @Builder.Default
    private boolean marketingOptIn = false;
    @Builder.Default
    private boolean suppressed = false;
    private Instant updatedAt;
}
