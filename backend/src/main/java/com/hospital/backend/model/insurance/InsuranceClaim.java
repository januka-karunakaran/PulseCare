package com.hospital.backend.model.insurance;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Data
@Document(collection = "insurance_claims")
public class InsuranceClaim {
    @Id
    private String id;

    @Indexed(unique = true)
    private String claimNumber;

    @Indexed
    private String patientId;

    private String facilityId;
    private String invoiceId;
    private String payerCode;
    private BigDecimal claimedAmount;
    private String currency = "LKR";
    private String status = "DRAFT";

    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;

    @Version
    private Long version;
}
