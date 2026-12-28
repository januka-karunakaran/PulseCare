package com.hospital.backend.model.medsafety;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StructuredDoseOrder {
    private MedicationIdentity medication;
    private BigDecimal doseAmount;
    private String doseUnit;     // mg, mcg, mL, IU
    private String route;        // ORAL, IV, IM, SC, TOPICAL
    private String frequency;    // OD, BD, TDS, QDS, PRN, STAT
    private Integer durationDays;
}
