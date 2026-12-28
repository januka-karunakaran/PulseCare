package com.hospital.backend.model.medsafety;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientDoseContext {
    private Integer ageYears;
    private Double weightKg;
    private Double egfrMlMin;
    private String hepaticImpairment; // NONE, MILD, MODERATE, SEVERE, UNKNOWN
    private Boolean pregnant;
}
