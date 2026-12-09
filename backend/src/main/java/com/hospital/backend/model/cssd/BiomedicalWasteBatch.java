package com.hospital.backend.model.cssd;

import java.math.BigDecimal;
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
@Document(collection = "biomedical_waste_batches")
public class BiomedicalWasteBatch {
    @Id
    private String id;
    private String facilityId;
    private String category;
    private BigDecimal quantity;
    private String unit;
    @Builder.Default
    private String status = "COLLECTED";
    private String disposalEvidenceRef;
    private Instant collectedAtUtc;
}
