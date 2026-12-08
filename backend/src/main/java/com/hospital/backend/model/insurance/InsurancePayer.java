package com.hospital.backend.model.insurance;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "insurance_payers")
public class InsurancePayer {
    @Id
    private String id;

    @Indexed(unique = true)
    private String payerCode;

    private String name;
    private String payerType;
    private String facilityId;
    private boolean active = true;
    private String connectivityMode = "NOT_CONFIGURED";
}
