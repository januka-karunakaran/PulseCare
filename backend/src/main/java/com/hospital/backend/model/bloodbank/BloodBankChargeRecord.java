package com.hospital.backend.model.bloodbank;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Data
@Document(collection = "blood_bank_charges")
public class BloodBankChargeRecord {
    @Id
    private String id;
    private String unitBarcode;
    private String patientId;
    private BigDecimal amount;
    private String status = "POSTED";

    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;
}
