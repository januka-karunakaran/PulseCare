package com.hospital.backend.model.bloodbank;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "blood_component_lineage")
public class BloodComponentLineage {
    @Id
    private String id;

    @Indexed(unique = true)
    private String childUnitBarcode;

    @Indexed
    private String parentUnitBarcode;

    private String componentCode;
    private String preparedBy;
    private Instant preparedAtUtc = Instant.now();
}
