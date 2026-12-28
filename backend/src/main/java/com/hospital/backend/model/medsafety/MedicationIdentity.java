package com.hospital.backend.model.medsafety;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicationIdentity {
    private String medicineCode;
    private String genericName;
    private String brandName;
    private String strength;
    private String form;
    private String route;
    private String codingSystem; // e.g. ATC, RXNORM, LOCAL
    private String codingValue;
    private String normalizedKey;
}
