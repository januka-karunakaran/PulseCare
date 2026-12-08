package com.hospital.backend.model.insurance;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Data
@Document(collection = "insurance_remittance_batches")
public class PayerRemittanceBatch {
    @Id
    private String id;

    @Indexed(unique = true)
    private String batchRef;

    private String payerCode;
    private BigDecimal totalAmount;
    private String currency = "LKR";
    private String payoutReference;

    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;
}
