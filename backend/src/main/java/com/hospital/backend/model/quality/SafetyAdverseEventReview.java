package com.hospital.backend.model.quality;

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
@Document(collection = "safety_adverse_event_reviews")
public class SafetyAdverseEventReview {
    @Id
    private String id;
    private String incidentId;
    private String facilityId;
    private String eventClassification;
    private String findings;
    @Builder.Default
    private String status = "UNDER_REVIEW";
}
