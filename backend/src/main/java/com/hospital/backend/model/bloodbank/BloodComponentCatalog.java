package com.hospital.backend.model.bloodbank;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "blood_component_catalog")
public class BloodComponentCatalog {
    @Id
    private String id;

    @Indexed(unique = true)
    private String componentCode;

    private String name;
    private String policyRef;
    private String policyVersion;
    private boolean policyApproved = false;
    private boolean active = false;
}
