package com.hospital.backend.model.transport;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Data
@Document(collection = "transport_charges")
public class TransportChargeRecord {
    @Id
    private String id;
    private String dispatchNumber;
    private String patientId;
    private BigDecimal amount;
    private String status = "POSTED";

    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;
}
