package com.hospital.backend.model.bloodbank;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "blood_storage_temp_logs")
public class BloodStorageTempLog {
    @Id
    private String id;
    private String siteCode;
    private String storageLocation;
    private double temperatureCelsius;
    private String provenance = "MANUAL_NOT_LIVE";
    private boolean excursionFlagged = false;
    private String recordedBy;
    private Instant recordedAtUtc = Instant.now();
}
