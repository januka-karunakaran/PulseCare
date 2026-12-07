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
@Document(collection = "imaging_study_metadata")
public class ImagingStudyMetadata {
    @Id
    private String id;
    @Indexed(unique = true)
    private String accessionNumber;
    @Indexed(unique = true)
    private String studyInstanceUid;
    private String orderId;
    private String patientId;
    private int seriesCount;
    private int sopInstanceCount;
    private String sourceProvenance; // METADATA_ONLY_NO_PACS
    private Instant registeredAt;
}
