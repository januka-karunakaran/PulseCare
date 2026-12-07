package com.hospital.backend.model.bloodbank;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "blood_transfusion_administrations")
public class TransfusionAdministration {
    @Id
    private String id;
    private String unitBarcode;
    private String patientId;
    private String administeredBy;
    private String status = "STARTED";
    private Instant startedAtUtc = Instant.now();

    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;
}
