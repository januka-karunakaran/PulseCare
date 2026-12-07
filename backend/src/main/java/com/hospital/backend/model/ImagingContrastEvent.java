package com.hospital.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "imaging_contrast_events")
public class ImagingContrastEvent {
    @Id
    private String id;
    @Indexed
    private String orderId;
    private String contrastAgent;
    private String volumeMl;
    private boolean allergyAndConsentVerified;
    private String documentedBy;
    private Instant documentedAt;
}
