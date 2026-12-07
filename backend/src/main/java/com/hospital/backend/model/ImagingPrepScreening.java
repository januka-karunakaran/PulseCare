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
@Document(collection = "imaging_prep_screenings")
public class ImagingPrepScreening {
    @Id
    private String id;
    @Indexed(unique = true)
    private String orderId;
    private boolean pregnancyScreened;
    private boolean implantScreened;
    private boolean contrastAllergyScreened;
    private String consentDocumentRef;
    private String documentedBy;
    private Instant documentedAt;
}
