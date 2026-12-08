package com.hospital.backend.model.insurance;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Data
@Document(collection = "insurance_adjudication_eobs")
public class ClaimAdjudicationEob {
    @Id
    private String id;
    private String claimNumber;
    private BigDecimal allowedAmount;
    private BigDecimal paidAmount;
    private BigDecimal deniedAmount;
    private BigDecimal patientResponsibility;
    private String payerSourceRef;
    private boolean immutable = true;
}
