package com.hospital.backend.model.insurance;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Document(collection = "insurance_invoice_snapshots")
public class ClaimInvoiceSnapshot {
    @Id
    private String id;
    private String invoiceId;
    private String patientId;
    private BigDecimal totalAmount;
    private String currency = "LKR";
    private String snapshotHash;
    private Instant capturedAtUtc = Instant.now();
}
