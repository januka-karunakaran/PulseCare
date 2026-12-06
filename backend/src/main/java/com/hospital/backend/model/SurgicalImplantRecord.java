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
@Document(collection = "surgical_implant_records")
public class SurgicalImplantRecord {
    @Id
    private String id;
    @Indexed
    private String caseId;
    private String patientId;
    @Indexed(unique = true)
    private String udiOrSerialNumber;
    private String lotNumber;
    private String manufacturer;
    private boolean recalled;
    private BigDecimal unitCostSnapshot;
    private String implantedBy;
    private Instant implantedAt;
}
