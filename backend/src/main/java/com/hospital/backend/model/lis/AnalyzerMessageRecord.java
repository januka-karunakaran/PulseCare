package com.hospital.backend.model.lis;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "lis_analyzer_messages")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyzerMessageRecord {

    @Id
    private String id;

    @Indexed(unique = true)
    private String messageControlId;

    private String instrumentId;

    private String specimenBarcode;

    private String patientId;

    private String testCode;

    private String measuredValue;

    private String unit;

    private String processingState; // PROCESSED, DUPLICATE_IGNORED, REJECTED

    private String createdResultId;

    private String errorMessage;

    private Instant receivedAt;
}
