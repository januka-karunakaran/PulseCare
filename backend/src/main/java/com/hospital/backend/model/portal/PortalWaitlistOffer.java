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
@Document(collection = "portal_waitlist_offers")
public class PortalWaitlistOffer {
    @Id
    private String id;
    @Indexed
    private String patientId;
    private String slotId;
    @Builder.Default
    private boolean waitlistConsentGiven = false;
    @Builder.Default
    private String status = "OFFERED";
    @Version
    private Long version;
    private Instant expiresAt;
}
