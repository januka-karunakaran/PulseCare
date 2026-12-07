package com.hospital.backend.model.bloodbank;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "blood_bedside_checklists")
public class BedsideTransfusionChecklist {
    @Id
    private String id;
    private String unitBarcode;
    private String patientId;
    private String policyVersion;
    private String verifierOne;
    private String verifierTwo;
    private boolean identityMatched;
    private boolean productMatched;
    private boolean passed;
    private Instant checkedAtUtc = Instant.now();
}
