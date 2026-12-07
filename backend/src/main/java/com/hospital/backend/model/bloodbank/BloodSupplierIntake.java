package com.hospital.backend.model.bloodbank;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "blood_supplier_intakes")
public class BloodSupplierIntake {
    @Id
    private String id;

    @Indexed(unique = true)
    private String externalUnitId;

    private String sourceFacilityCode;
    private String shipmentManifestId;
    private String supplierLicenseRef;
    private String sourceIntegrationStatus = "NOT_CONFIGURED_MANUAL_RECEIPT";
    private String receivedBy;
    private Instant receivedAtUtc = Instant.now();
}
