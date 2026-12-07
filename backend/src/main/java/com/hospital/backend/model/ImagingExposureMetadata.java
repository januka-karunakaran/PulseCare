package com.hospital.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "imaging_exposure_metadata")
public class ImagingExposureMetadata {
    @Id
    private String id;
    @Indexed
    private String orderId;
    private BigDecimal doseValue;
    private String doseUnit; // mGy, mSv, dGy*cm2
    private String dataSource; // MANUAL_REPORTED_NOT_LIVE
    private String documentedBy;
    private Instant documentedAt;
}
