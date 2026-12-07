package com.hospital.backend.model.bloodbank;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "blood_unit_reservations")
public class BloodUnitReservation {
    @Id
    private String id;

    @Indexed(unique = true)
    private String unitBarcode;

    private String requestNumber;
    private String patientId;
    private String reservedBy;
    private Instant reservedAtUtc = Instant.now();
    private boolean active = true;
}
