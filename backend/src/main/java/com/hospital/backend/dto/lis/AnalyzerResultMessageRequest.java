package com.hospital.backend.dto.lis;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyzerResultMessageRequest {

    @NotBlank(message = "Message control ID is required")
    private String messageControlId;

    @NotBlank(message = "Instrument ID is required")
    private String instrumentId;

    @NotBlank(message = "Specimen barcode is required")
    private String specimenBarcode;

    private String expectedPatientId;

    @NotBlank(message = "Test code is required")
    private String testCode;

    private Double numericValue;
    private String textValue;
    private String unit;
}
